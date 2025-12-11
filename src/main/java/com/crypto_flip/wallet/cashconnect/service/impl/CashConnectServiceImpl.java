package com.crypto_flip.wallet.cashconnect.service.impl;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import com.crypto_flip.core.exception.ResourceNotFoundException;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.user.entity.User;
import com.crypto_flip.user.enums.UserType;
import com.crypto_flip.user.repositories.UserRepository;
import com.crypto_flip.wallet.builder.AccountNameLookUpBuilder;
import com.crypto_flip.wallet.builder.BankResponseBuilder;
import com.crypto_flip.wallet.cashconnect.dto.request.AuthRequest;
import com.crypto_flip.wallet.cashconnect.dto.response.AccountNameLookUpResponse;
import com.crypto_flip.wallet.cashconnect.dto.response.AuthResponse;
import com.crypto_flip.wallet.cashconnect.dto.response.BankListResponse;
import com.crypto_flip.wallet.cashconnect.service.CashConnectService;
import com.crypto_flip.wallet.dto.response.BankResponse;
import com.crypto_flip.wallet.entity.Bank;
import com.crypto_flip.wallet.repositories.BankRepository;
import com.crypto_flip.wallet.repositories.WalletRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class CashConnectServiceImpl implements CashConnectService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BankRepository bankRepository;
    private final WalletRepository walletRepository;
    private final ObjectMapper objectMapper;

    private final RestClient paymentRestClient;
    private final String username;
    private final String partnerCode;
    private final String password;

    private volatile String bearerToken;

    private final static Logger log = LoggerFactory.getLogger(CashConnectServiceImpl.class);

    public CashConnectServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, BankRepository bankRepository,
                                  WalletRepository walletRepository, ObjectMapper objectMapper,
                                  @Qualifier("cashConnectPaymentRestClient") RestClient cashConnectPaymentRestClient,
                                  @Value("${payment.cash_connect.auth.username}") String username,
                                  @Value("${payment.cash_connect.auth.partner-code}") String partnerCode,
                                  @Value("${payment.cash_connect.auth.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.bankRepository = bankRepository;
        this.walletRepository = walletRepository;
        this.objectMapper = objectMapper;
        this.paymentRestClient = cashConnectPaymentRestClient;
        this.username = username;
        this.partnerCode = partnerCode;
        this.password = password;
    }

    @PostConstruct
    public void init(){
        refreshToken();
        log.info("Cash connect auth token fetched at startup. ");
    }

    public String getBearerToken(){
        // defensive: if something clears the token, lazily refresh
        if (bearerToken == null || bearerToken.isBlank()){
            refreshToken();
        }
        return bearerToken;
    }


    /** Always calls the auth endpoint and returns a fresh Bearer token. */
    @Override
    public synchronized void refreshToken() {
        try {
            var req = new AuthRequest(partnerCode, username, password);

            String bodyStr =  paymentRestClient.post()
                    .uri(b -> b.path("/authenticationservice/rest/api/generate/auth/token").build())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(req)
                    .retrieve()
                    .body(String.class); // already decrypted by interceptor

            AuthResponse authResponse = objectMapper.readValue(bodyStr, AuthResponse.class);
            if (authResponse.responseCode() == null || authResponse.responseCode() != 200){
                throw new IllegalStateException("Auth failed: " + authResponse.responseMessage());
            }

            String token = (authResponse.data() != null) ? authResponse.data().token() : null;
            if (token == null || token.isBlank()) {
                throw new IllegalStateException("Auth response missing token: " + bodyStr);
            }

            this.bearerToken = token; //cache it
            log.info("payment provider auth OK (token cached). ");

        } catch (RestClientResponseException rre) {
            log.error("Auth HTTP error {}: {}", rre.getStatusCode().value(), rre.getResponseBodyAsString());
            throw new IllegalStateException("Auth HTTP error", rre);
        } catch (Exception e) {
            log.error("Auth error", e);
            throw new IllegalStateException("Auth error", e);
        }
    }



    /**
     * @return
     */
        @Override
        //@Cacheable(cacheNames = "bankList", key = "'allBanks'", sync = true)
        public List<BankResponse> handleFetchBankListFromProvider() {
            log.info("Entered bank list method (cache *miss* OR cache disabled path)");

            List<Bank> bankResponses = bankRepository.findAllByOrderByNameAsc();

            if (!bankResponses.isEmpty()){
                log.info("Returning bank list from DB (cached result will be stored now)");
                return bankResponses.stream().map(BankResponseBuilder::toDto).toList();
            }

            log.info("Fetching bank list from Provider API");
            try {

                var providerJson = paymentRestClient.get()
                        .uri(builder -> builder.path("/virtualaccountservice/rest/api/fetch/banklist")
                                .build())
                        .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + getBearerToken())
                        .retrieve()
                        .body(JsonNode.class);

                log.info("Fetch bank list raw response: {}", providerJson);

                JsonNode listNode = providerJson.path("data").path("bankList");

                if (!listNode.isArray()) {
                    log.warn("Unexpected provider payload: data.bankList is not an array");
                    throw new IllegalArgumentException("Unexpected provider response while fetching bank list");
                }

                List<BankListResponse> items = objectMapper
                        .readerFor(new TypeReference<List<BankListResponse>>() {})
                        .readValue(listNode);

                if (items.isEmpty()) {
                    log.warn("Provider returned empty bank list");
                    // treat this as "no banks" rather than an HTTP-level response
                    return List.of();
                }

                // 5) Map provider items -> entities and save
                List<Bank> toSave = items.stream()
                        .filter(i -> i.bankCode() != null && !i.bankCode().isBlank())
                        .map(BankResponseBuilder::fromProvider)
                        .toList();

                List<Bank> saved = bankRepository.saveAll(toSave);

                // 6) Return saved rows (sorted for consistency)
                return   saved.stream()
                        .sorted(Comparator.comparing(Bank::getName, String.CASE_INSENSITIVE_ORDER))
                        .map(BankResponseBuilder::toDto)
                        .toList();

            } catch (Exception ex) {
                log.error("Unexpected error while fetching bank list", ex);
                throw new IllegalStateException("Unexpected error while fetching bank list", ex);
            }
        }

    /**
     * @param bankCode
     * @param accountNumber
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleAccountNameLookup(String bankCode, String accountNumber, AuthenticationIdentity authenticationIdentity) {

        // 1) Ensure the caller exists (throws 404 if not)
        userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(() -> new ResourceNotFoundException("user not found"));

        try {
            JsonNode providerJson = paymentRestClient.get()
                    .uri(b -> b.path("/virtualaccountservice/rest/api/account/name/inter/lookup")
                            .pathSegment(bankCode, accountNumber)
                            .build())
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getBearerToken())
                    .retrieve()
                    .body(JsonNode.class);

            log.info("Account name lookup raw response: {}", providerJson);

            AccountNameLookUpResponse response= AccountNameLookUpBuilder.toDto(objectMapper, providerJson);


            return ResponseEntity.ok(
                    ResponseUtil.success(0, "Name retrieved successfully", response, null)
            );

        }catch (RestClientResponseException rre) {
            // Provider returned 4xx/5xx with a body
            log.warn("Provider error  {} during account name lookup: {}", rre.getStatusCode().value(), rre.getResponseBodyAsString());

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ResponseUtil.error(99, "Provider error fetching account name", null, null));

        } catch (ResourceAccessException rae) {
            // Network-level issues: connect/read timeout, TLS, DNS, etc.
            log.error("Network error during account name lookup: {}", rae.getMessage());

            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(ResponseUtil.error(97, "Network timeout contacting provider", null, null));

        } catch (Exception ex) {
            // Anything else: parsing, unexpected runtime issues, etc.
            log.error("Unexpected error during account name lookup", ex);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseUtil.error(96, "Unexpected error fetching account name", null, null));
        }
    }



    /**
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchPoolBalance(AuthenticationIdentity authenticationIdentity) {
        User admin = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (admin == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "User not found", null, null));
        }
        if (!UserType.ADMIN.equals(admin.getUserType())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ResponseUtil.error(99, "Access denied", null, null));
        }

        try {
            // 3) call provider
            JsonNode providerResp = paymentRestClient.get()
                    .uri(b -> b.path("/accountservice/rest/api/collection/pool/balance").build())
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getBearerToken())
                    .retrieve()
                    .body(JsonNode.class);  // <- decrypted by your interceptor, then deserialized

            log.info("Pool balance  raw response: {}", providerResp);

            // TODO: map providerResp to  result DTO and process response
            return ResponseEntity.ok(ResponseUtil.success(0, "Pool Balance fetched", providerResp, null));

        } catch (RestClientResponseException rre) {
            // provider returned 4xx/5xx
            log.warn("Provider Pool Balance {} {}", rre.getStatusCode().value(), rre.getResponseBodyAsString());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ResponseUtil.error(99, "Provider error during disbursement", null, null));

        } catch (ResourceAccessException rae) {
            // network/timeouts
            log.error("Network/timeout during fetching pool balance: {}", rae.getMessage());
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(ResponseUtil.error(97, "Network timeout contacting provider", null, null));

        } catch (Exception ex) {
            log.error("Unexpected error during disbursement", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ResponseUtil.error(96, "Unexpected error processing disbursement", null, null));
        }

    }


    /**
     * @param request
     * @return
     */
    @Override
    public DisbursementResponse createDisbursement(DisbursementCashConnectRequest request) {
        try {
            DisbursementResponse providerResp = paymentRestClient.post()
                    .uri(b -> b.path("/virtualaccountservice/rest/api/inter/bank/disbursement").build())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getBearerToken())
                    .body(request)
                    .retrieve()
                    .body(DisbursementResponse.class);

            log.info("CashConnect disbursement raw response: {}", providerResp);
            return providerResp;

        } catch (RestClientResponseException rre) {
            // If 401, try refresh once
            if (rre.getStatusCode().value() == 401) {
                log.warn("Token expired, refreshing and retrying disbursement...");
                refreshToken();
                return createDisbursement(request); // single retry
            }
            log.warn("CashConnect disbursement HTTP error {}: {}", rre.getStatusCode().value(), rre.getResponseBodyAsString());
            throw rre;
        } catch (ResourceAccessException rae) {
            log.error("CashConnect disbursement network error: {}", rae.getMessage());
            throw rae;
        }
    }

    /**
     * @param disbursementReference
     * @return
     */
    @Override
    public DisbursementResponse getDisbursementStatus(String disbursementReference) {
        try {
            DisbursementResponse providerResp = paymentRestClient.get()
                    .uri(b -> b
                            .path("/virtualaccountservice/rest/api/query/transaction/")
                            .pathSegment(disbursementReference, "status")
                            .build())
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + getBearerToken())
                    .retrieve()
                    .body(DisbursementResponse.class);

            log.info("CashConnect status raw response ({}): {}", disbursementReference, providerResp);
            return providerResp;

        } catch (RestClientResponseException rre) {
            if (rre.getStatusCode().value() == 401) {
                log.warn("Token expired, refreshing and retrying status...");
                refreshToken();
                return getDisbursementStatus(disbursementReference);
            }
            log.warn("CashConnect status HTTP error {}: {}", rre.getStatusCode().value(), rre.getResponseBodyAsString());
            throw rre;
        } catch (ResourceAccessException rae) {
            log.error("CashConnect status network error: {}", rae.getMessage());
            throw rae;
        }
    }





    private String snippet(String s) {
        if (s == null) return null;
        return s.length() > 500 ? s.substring(0, 500) + "…" : s;
    }


    private static String textOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return v != null && !v.isNull() ? v.asText() : null;
    }


    private String generateDisbursementReference() {
        // short, unique, traceable. tweak as needed.
        // e.g. BAY-<yyMMddHHmmss>-<4 random> or a ULID/UUID shortened.
        String ts = DateTimeFormatter.ofPattern("yyMMddHHmmss").format(java.time.LocalDateTime.now(java.time.ZoneOffset.UTC));
        int rnd = (int)(Math.random() * 9000) + 1000;
        return "SIRYOUNGTECH-" + ts + "-" + rnd;
    }

    private String generateNarration(DisbursementInitiateRequest req) {
        // keep it concise but informative; provider limits may apply
        return "Payment withdrawal to " + req.bankCode() + " " + req.accountNumber();
    }

}

