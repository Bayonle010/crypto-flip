package com.crypto_flip.wallet.service.impl;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.GenericResponse.ResponseUtil;
import com.bayfi.core.email.models.MessageType;
import com.bayfi.core.email.models.Param;
import com.bayfi.core.email.service.MessagingHandler;
import com.bayfi.core.exception.ResourceNotFoundException;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.core.util.NumberUtils;
import com.bayfi.notification.template.EmailTemplate;
import com.bayfi.transaction.entity.Transactions;
import com.bayfi.transaction.enums.TransactionCategory;
import com.bayfi.transaction.enums.TransactionStatus;
import com.bayfi.transaction.enums.TransactionType;
import com.bayfi.transaction.repository.TransactionRepository;
import com.bayfi.user.entity.User;
import com.bayfi.user.repositories.UserRepository;
import com.bayfi.wallet.builder.DisbursementResponseBuilder;
import com.bayfi.wallet.cashconnect.dto.request.DisbursementCashConnectRequest;
import com.bayfi.wallet.cashconnect.dto.response.DisbursementResponse;
import com.bayfi.wallet.cashconnect.dto.response.ProviderDisbursementErrorResponse;
import com.bayfi.wallet.cashconnect.service.CashConnectService;
import com.bayfi.wallet.dto.request.DisbursementInitiateRequest;
import com.bayfi.wallet.dto.response.BankResponse;
import com.bayfi.wallet.dto.response.DisbursementSuccessResponse;
import com.bayfi.wallet.entity.Disbursement;
import com.bayfi.wallet.entity.ProviderDisbursementResponse;
import com.bayfi.wallet.entity.Wallet;
import com.bayfi.wallet.enums.DisbursementStatus;
import com.bayfi.wallet.repositories.DisbursementRepository;
import com.bayfi.wallet.repositories.ProviderDisbursementResponseRepository;
import com.bayfi.wallet.repositories.WalletRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class PaymentServiceImpl implements com.bayfi.wallet.service.PaymentService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final DisbursementRepository disbursementRepository;
    private final ProviderDisbursementResponseRepository providerSnapRepo;
    private final TransactionRepository transactionRepository;
    private final CashConnectService cashConnectService;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final String partnerCode;
    private final MessagingHandler messagingHandler;

    public PaymentServiceImpl(UserRepository userRepository,
                              WalletRepository walletRepository,
                              DisbursementRepository disbursementRepository,
                              ProviderDisbursementResponseRepository providerSnapRepo,
                              TransactionRepository transactionRepository,
                              CashConnectService cashConnectService, PasswordEncoder passwordEncoder, ObjectMapper objectMapper,
                              @Value("${payment.cash_connect.auth.partner-code}") String partnerCode, MessagingHandler messagingHandler) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.disbursementRepository = disbursementRepository;
        this.providerSnapRepo = providerSnapRepo;
        this.transactionRepository = transactionRepository;
        this.cashConnectService = cashConnectService;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
        this.partnerCode = partnerCode;
        this.messagingHandler = messagingHandler;
    }

    // ====== public entrypoint ======

    @Override
    @Transactional
    public ResponseEntity<ApiResponse> disburse(DisbursementInitiateRequest request, AuthenticationIdentity auth, String idempotencyKey) {

        // 0) validate idempotency key (MUST be uuid v4)
        if (!isValidUuidV4(idempotencyKey)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ResponseUtil.error(99, "Idempotency-Key must be UUID v4", null, null));
        }
        String normKey = idempotencyKey.trim().toLowerCase();

        // 1) check if this idempotency was already processed
        Optional<Disbursement> existing = disbursementRepository.findByClientIdempotencyKey(normKey);
        if (existing.isPresent()) {
            Disbursement d = existing.get();
            DisbursementSuccessResponse response = DisbursementResponseBuilder.toDto(d);
            return ResponseEntity.ok(
                    ResponseUtil.success(0, "Disbursement already processed", response, "" )
            );
        }

        // 2) load user
        User user = userRepository.findById(UUID.fromString(auth.getId())).orElseThrow(() -> new ResourceNotFoundException("user not found"));

        // 3) validate PIN
        if (request.pin() == null || !request.pin().matches("\\d{4}")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "Invalid PIN format", null, null));
        }

        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body(ResponseUtil.error(99, "Amount must be greater than zero", null, null));
        }

        if (!passwordEncoder.matches(request.pin(), user.getPinHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ResponseUtil.error(99, "Incorrect PIN", null, null));
        }

        // 4) fetch wallet
        Wallet wallet = walletRepository.findByUserId(user.getId()).orElseThrow(() -> new ResourceNotFoundException("wallet not found"));

        // 5) validate account number
        if (!request.accountNumber().matches("\\d{10}")) {
            return ResponseEntity.badRequest().body(ResponseUtil.error(99, "Account number must be 10 digits", null, null));
        }

        // 6) check available balance
        if (wallet.getBalance().compareTo(request.amount()) < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "Insufficient wallet balance", null, null));
        }

        // 7) check tier daily debit limit (if any)
        if (wallet.getTier() != null && wallet.getTier().getDailyDebitLimit() != null
                && wallet.getTier().getDailyDebitLimit().compareTo(BigDecimal.ZERO) > 0) {

            var today = todayRange();
            BigDecimal already = disbursementRepository
                    .sumSuccessfulForWalletAndDay(wallet.getId(), today.start(), today.end());

            BigDecimal totalIfThis = already.add(request.amount());
            if (totalIfThis.compareTo(wallet.getTier().getDailyDebitLimit()) > 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "Daily debit limit exceeded", null, null));
            }
        }

        // 8) build provider reference from idempotency key
        String providerRef = buildProviderRef(normKey);
        String narration = "Payment withdrawal to " + request.bankCode() + " " + request.accountNumber();

        // 9) save local disbursement as PENDING
        Disbursement d = Disbursement.builder()
                .reference(providerRef)
                .clientIdempotencyKey(normKey)
                .wallet(wallet)
                .amount(request.amount())
                .accountNumber(request.accountNumber())
                .accountName(request.accountName())
                .bankCode(request.bankCode())
                .narration(narration)
                .status(DisbursementStatus.PENDING)
                .build();
        d = disbursementRepository.save(d);

        // 10) call provider
        DisbursementResponse providerResp;
        try {
            var providerReq = new DisbursementCashConnectRequest(
                    providerRef,
                    request.amount(),
                    request.accountNumber(),
                    request.accountName(),
                    request.bankCode(),
                    narration
            );
            providerResp = cashConnectService.createDisbursement(providerReq);
        } catch (Exception e) {
            log.warn("Provider call failed for {}: {}", providerRef, e.getMessage());
            // we leave disbursement as PENDING
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                    .body(ResponseUtil.error(99, "Network timeout contacting provider", null, null));
        }

        // 11) store snapshot
        persistSnapshotFromResponse(providerResp);

        // 12) interpret provider response
        Integer respCode = providerResp.responseCode();
        String psc = providerResp.processorStatusCode();

        // success immediately
        if (respCode != null && respCode == 200 && "00".equals(psc)) {
            boolean ok = finalizeSuccess(d.getId(), providerResp);
            if (!ok) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ResponseUtil.error(99, "Insufficient wallet balance at finalize", null, null));
            }



            return ResponseEntity.ok(ResponseUtil.success(0, "Transaction successful", DisbursementResponseBuilder.toDto(d), null));
        }

        // pending —> short poll
        if (respCode != null && respCode == 200 && "09".equals(psc)) {
            return finalizeViaStatus(providerRef, d);
        }

        // anything else —> failed
        DisbursementSuccessResponse errDto = DisbursementResponseBuilder.toDto(d);

        markFailed(d.getId(), providerResp.responseMessage(), toJson(providerResp));

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ResponseUtil.error(99, "Provider error during disbursement", "", errDto));
    }

    /**
     * @param reference
     */
    @Override
    public ResponseEntity<ApiResponse> reconcileDisbursementByReference(String reference) {

        var opt = disbursementRepository.findByReference(reference);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ResponseUtil.error(99, "Disbursement not found for reference: " + reference, null, null));
        }

        var d = opt.get();

        // 2) if already SUCCESS -> just return current state
        if (d.getStatus() == DisbursementStatus.SUCCESS) {

            return ResponseEntity.ok(
                    ResponseUtil.success(0, "Already successful", DisbursementResponseBuilder.toDto(d), null)
            );
        }

        // 3) call provider status endpoint
        DisbursementResponse status;
        try {
            status = cashConnectService.getDisbursementStatus(reference);
        } catch (Exception e) {
            return ResponseEntity.status(502).body(ResponseUtil.error(99, "Could not contact provider to resolve", null, null));
        }

        // 4) store snapshot
        persistSnapshotFromResponse(status);

        // 5) interpret result

        // provider says SUCCESS
        if (status.responseCode() != null
                && status.responseCode() == 200
                && "00".equals(status.processorStatusCode())) {

            boolean ok = finalizeSuccess(d.getId(), status);
            if (!ok) {
                // this means: provider has paid out, but our wallet doesn't have balance anymore
                // ops will have to fix this manually
                return ResponseEntity.status(409)
                        .body(ResponseUtil.error(99, "Insufficient wallet balance at finalize (manual fix required)", null, null));
            }

            return ResponseEntity.ok(
                    ResponseUtil.success(0, "Transaction successful (resolved by support)", DisbursementResponseBuilder.toDto(d), null)
            );
        }

        // provider still says PENDING
        if (status.responseCode() != null
                && status.responseCode() == 200
                && "09".equals(status.processorStatusCode())) {

            setProcessing(d.getId(), status.processorStatusCode(), toJson(status));

            var pendDto = new ProviderDisbursementErrorResponse(
                    d.getReference(),
                    "09",
                    "Provider still processing"
            );

            return ResponseEntity.status(202).body(ResponseUtil.success(0, "Still processing at provider", pendDto, null));
        }

        // provider says FAILED / DUPLICATE / anything else
        markFailed(d.getId(), status.responseMessage(), toJson(status));

        var errDto = new ProviderDisbursementErrorResponse(
                d.getReference(),
                status.processorStatusCode(),
                status.responseMessage()
        );

        return ResponseEntity.status(400)
                .body(ResponseUtil.error(99, "Provider marked transaction as failed", "", errDto));

    }

    @Override
    public ResponseEntity<ApiResponse> handleFetchBankList(AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));

        List<BankResponse> response = cashConnectService.handleFetchBankListFromProvider();

        return ResponseEntity.ok(
                ResponseUtil.success(0, "Bank list retrieved successfully", response, null)
        );
    }

    // ====== helper methods ======

    private boolean isValidUuidV4(String key) {
        if (key == null) return false;
        // simple v4 check (xxxxxxxx-xxxx-4xxx-[89ab]xxx-xxxxxxxxxxxx)
        return key.trim().matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-4[0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$");
    }

    private String buildProviderRef(String normKey) {
        return partnerCode + "-" + normKey;
    }

    private record DayRange(Instant start, Instant end) {
    }

    private DayRange todayRange() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant start = today.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end = today.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return new DayRange(start, end);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return null;
        }
    }

    private void persistSnapshotFromResponse(DisbursementResponse pr) {
        if (pr == null) return;
        if (pr.data() == null) {
            // we can still store top-level
            providerSnapRepo.save(
                    ProviderDisbursementResponse.builder()
                            .reference(null) // we don't have disbursement ref in top level
                            .responseCode(pr.responseCode())
                            .processorStatusCode(pr.processorStatusCode())
                            .responseMessage(pr.responseMessage())
                            .rawPayload(toJson(pr))
                            .build()
            );
            return;
        }
        providerSnapRepo.save(
                ProviderDisbursementResponse.builder()
                        .reference(pr.data().transactionReference()) // or your providerRef if they echo it
                        .responseCode(pr.responseCode())
                        .processorStatusCode(pr.processorStatusCode())
                        .responseMessage(pr.responseMessage())
                        .sessionId(pr.data().sessionId())
                        .transactionId(pr.data().transactionId())
                        .transactionReference(pr.data().transactionReference())
                        .beneficiaryAccountNumber(pr.data().beneficiaryAccountNumber())
                        .beneficiaryBankCode(pr.data().beneficiaryBankCode())
                        .beneficiaryBankName(pr.data().beneficiaryBankName())
                        .currency(pr.data().currency())
                        .transactionValueAmount(parseBigDecimal(pr.data().transactionValueAmount()))
                        .transactionFeeAmount(parseBigDecimal(pr.data().transactionFeeAmount()))
                        .transactionAmount(parseBigDecimal(pr.data().transactionAmount()))
                        .rawPayload(toJson(pr))
                        .build()
        );
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ResponseEntity<ApiResponse> finalizeViaStatus(String providerRef, Disbursement d) {
        int[] waits = {2000, 4000};
        for (int w : waits) {
            sleep(w);
            try {
                DisbursementResponse status = cashConnectService.getDisbursementStatus(providerRef);
                persistSnapshotFromResponse(status);

                if (status.responseCode() != null
                        && status.responseCode() == 200
                        && "00".equals(status.processorStatusCode())) {

                    boolean ok = finalizeSuccess(d.getId(), status);
                    if (!ok) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(ResponseUtil.error(99, "Insufficient wallet balance at finalize", null, null));
                    }

                    return ResponseEntity.ok(ResponseUtil.success(0, "Transaction successful", DisbursementResponseBuilder.toDto(d), null));
                }

                if (status.responseCode() != null
                        && status.responseCode() == 200
                        && "09".equals(status.processorStatusCode())) {
                    setProcessing(d.getId(), status.processorStatusCode(), toJson(status));
                    continue;
                }

                // terminal
//                var err = new ProviderDisbursementErrorResponse(
//                        d.getReference(),
//                        status.processorStatusCode(),
//                        status.responseMessage()
//                );
                markFailed(d.getId(), status.responseMessage(), toJson(status));

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ResponseUtil.error(99, "Transaction failed at provider", "", null));

            } catch (Exception e) {
                log.warn("Status check failed for {}: {}", providerRef, e.getMessage());
            }
        }

        // still pending
        var pendingDto = new ProviderDisbursementErrorResponse(
                d.getReference(),
                "09",
                "Provider still processing"
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ResponseUtil.success(0, "Processing", pendingDto, null));
    }

    @Transactional
    public boolean finalizeSuccess(UUID disbursementId, DisbursementResponse providerResp) {
        Disbursement d = disbursementRepository.findById(disbursementId).orElseThrow(()-> new ResourceNotFoundException("disbursement not request not found"));

        if(d.getStatus() == DisbursementStatus.SUCCESS){
            return true;
        }

        Wallet wallet = d.getWallet();

        // hard check again
        if (wallet.getBalance().compareTo(d.getAmount()) < 0) {
            return false;
        }

        // deduct
        wallet.setBalance(wallet.getBalance().subtract(d.getAmount()));
        walletRepository.save(wallet);

        // mark success
        d.setStatus(DisbursementStatus.SUCCESS);
        d.setProviderResponseCode(providerResp.responseCode());
        d.setProcessorStatusCode(providerResp.processorStatusCode());
        d.setProviderRaw(toJson(providerResp));
        if (providerResp.data() != null) {
            d.setProviderTransactionReference(providerResp.data().transactionReference());
            d.setProviderTransactionId(providerResp.data().transactionId());
            d.setProviderSessionId(providerResp.data().sessionId());
        }
        disbursementRepository.save(d);

        // persist transaction
        Transactions tx = Transactions.builder()
                .amount(d.getAmount())
                .transactionFees(BigDecimal.ZERO)
                .currency(providerResp.data() != null ? providerResp.data().currency() : "NGN")
                .senderId(wallet.getUser().getId().toString())
                .senderName(wallet.getUser().getFirstname())
                .senderAccountNumber(wallet.getWalletRef())
                .senderAccountBalanceBefore(wallet.getBalance().add(d.getAmount()))
                .senderAccountBalanceAfter(wallet.getBalance())
                .receiverAccountNumber(d.getAccountNumber())
                .transactionReference(NumberUtils.generateTransactionReference(TransactionType.Debit, TransactionCategory.WALLET_WITHDRAWAL))
                .providerReference(providerResp.data() != null ? providerResp.data().transactionReference() : null)
                .transactionType(TransactionType.Debit)
                .transactionStatus(TransactionStatus.SUCCESSFUL)
                .transactionCategory(TransactionCategory.WALLET_WITHDRAWAL)
                .build();
        transactionRepository.save(tx);

        // SEND EMAIL TO USER;

        //send email to user
        ZoneId timeZone = ZoneId.of("Africa/Lagos");

        Instant now = Instant.now();
        ZonedDateTime userTime = now.atZone(timeZone);
        String date = userTime.format(DateTimeFormatter.ofPattern("dd MMMM uuuu"));
        String year = String.valueOf(userTime.getYear());
        try {
            List<Param> params = new ArrayList<>();
            params.add(Param.builder().name("customer_name").value(wallet.getUser().getFirstname()).build());
            params.add(Param.builder().name("amount").value(String.valueOf(tx.getAmount())).build());
            params.add(Param.builder().name("narration").value(String.valueOf(tx.getDescription())).build());
            params.add(Param.builder().name("date_long").value(String.valueOf(date)).build());
            params.add(Param.builder().name("new_balance").value(String.valueOf(wallet.getBalance())).build());
            params.add(Param.builder().name("year").value(year).build());

            log.info("the following param is being sent to resolved support email template {}", params);

            messagingHandler
                    .sendEmailNotificationToQueue(List.of(wallet.getUser().getEmail()), new ArrayList<>(), new ArrayList<>(),
                            MessageType.Template, EmailTemplate.DEBIT_TRANSACTION, "NEW TRANSACTION", "noreply@bayfiapp.com", params, true);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        return true;
    }

    @Transactional
    public void setProcessing(UUID disbursementId, String processorStatusCode, String raw) {
        disbursementRepository.findById(disbursementId).ifPresent(d -> {
            d.setStatus(DisbursementStatus.PROCESSING);
            d.setProcessorStatusCode(processorStatusCode);
            d.setProviderRaw(raw);
            disbursementRepository.save(d);
        });
    }

    @Transactional
    public void markFailed(UUID disbursementId, String message, String raw) {
        disbursementRepository.findById(disbursementId).ifPresent(d -> {
            d.setStatus(DisbursementStatus.FAILED);
            d.setProviderRaw(raw);
            d.setProcessorStatusCode("FAILED");
            disbursementRepository.save(d);
        });
    }
}
