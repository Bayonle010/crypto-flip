package com.crypto_flip.crypto.service.impl;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import com.crypto_flip.core.exception.ResourceNotFoundException;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.crypto.dto.request.CryptoRateRequest;
import com.crypto_flip.crypto.dto.response.CryptoRateResponse;
import com.crypto_flip.crypto.dto.response.DepositAddressResponse;
import com.crypto_flip.crypto.dto.response.MasterWalletResponse;
import com.crypto_flip.crypto.entity.AddressCursor;
import com.crypto_flip.crypto.entity.CryptoRate;
import com.crypto_flip.crypto.entity.DepositAddress;
import com.crypto_flip.crypto.entity.MasterWallet;
import com.crypto_flip.crypto.enums.BlockchainType;
import com.crypto_flip.crypto.repository.AddressCursorRepository;
import com.crypto_flip.crypto.repository.CryptoRateRepository;
import com.crypto_flip.crypto.repository.DepositAddressRepository;
import com.crypto_flip.crypto.repository.MasterWalletRepository;
import com.crypto_flip.crypto.service.CryptoService;
import com.crypto_flip.user.entity.User;
import com.crypto_flip.user.enums.UserType;
import com.crypto_flip.user.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service("CryptoService")
public class CryptoServiceImpl implements CryptoService {

    private final MasterWalletRepository masterWalletRepository;
    private final WebClient tatumWebClient;
    private final static Logger logger = LoggerFactory.getLogger(CryptoServiceImpl.class);
    private final DepositAddressRepository depositAddressRepository;
    private final AddressCursorRepository addressCursorRepository;
    private final UserRepository userRepository;
    private final CryptoRateRepository cryptoRateRepository;
    private final SubscriptionService subscriptionService;


    /**
     * @param blockchainType
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleGenerateMasterWallet(BlockchainType blockchainType) {

        Optional<MasterWallet> existingWallet = masterWalletRepository.findByBlockchainType(blockchainType.name());
        if (existingWallet.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    ResponseUtil.success(0, "MasterWallet already exists for {}", existingWallet.get().getBlockchainType(), null));
        }

        String uriPath = getUriPathForBlockchain(blockchainType);

        MasterWalletResponse body;
        try {
            body = tatumWebClient.get()
                    .uri(uriPath)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, resp ->
                            resp.bodyToMono(String.class)
                                    .map(msg -> new RuntimeException("Tatum error " + resp.statusCode() + ": " + msg)))
                    .bodyToMono(MasterWalletResponse.class)
                    .block();
        } catch (Exception e) {
            logger.error("Tatum call failed for {}: {}", blockchainType, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(ResponseUtil.error(99, "Failed to generate master wallet from provider", "", null));

        }

        if (body == null) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(ResponseUtil.error(99, "Empty response from provider", "", null));
        }

        MasterWallet wallet = new MasterWallet();
        wallet.setBlockchainType(blockchainType.name());
        wallet.setXpub(body.getXpub());                   // safe to store
        wallet.setAddress(body.getAddress());             // SOL/TRON etc.
        wallet.setPrivateKey(body.getPrivateKey());       // TODO: encrypt (Jasypt/KMS)
        wallet.setMnemonic(body.getMnemonic());           // TODO: encrypt (Jasypt/KMS)

        masterWalletRepository.save(wallet);

        return ResponseEntity.ok(ResponseUtil.success(0, "Master wallet generated", body, ""));
    }


    /**
     * @Param userId
     */
    @Async
    @Transactional
    @Override
    public void handleGenerateCryptoDepositAddress(UUID userId) {
        for (BlockchainType chain : BlockchainType.values()) {
            try {
                DepositAddressResponse response = ensureDepositAddressForChainPerUser(userId, chain);
                if (response.isCreated()) {
                    logger.info("Created address user={} chain={} addr={} index={}",
                            response.getUserId(), response.getChain(), response.getAddress(), response.getAddressIndex());
                } else {
                    logger.info("Address already existed user={} chain={}", userId, chain);
                }
            } catch (Exception e) {
                logger.error("Provisioning failed user={} chain={}: {}", userId, chain, e.getMessage(), e);
            }
        }
    }

    /**
     * @param cryptoRateRequest 
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleCreateUsdToNgnRate(CryptoRateRequest cryptoRateRequest, AuthenticationIdentity authenticationIdentity) {

        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElse(null);
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if (!authenticatedUser.getUserType().equals(UserType.ADMIN)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ResponseUtil.error(99, "Access denied to update exchange rates", null, null));
        }

        CryptoRate rate = new CryptoRate();
        rate.setUsdToNgnRate(cryptoRateRequest.exchangeRate());
        rate.setCreated_by(authenticatedUser.getId());
        cryptoRateRepository.save(rate);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Rate Upload successfully", "", ""));
    }

    /**
     * @return 
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchLatestUsdToNgnRate() {
        CryptoRate cryptoRate = cryptoRateRepository.findTopByOrderByCreatedAtDesc()
                .orElseThrow(()-> new ResourceNotFoundException("active crypto rate not found"));

        CryptoRateResponse response = CryptoRateResponse.builder()
                .rate(cryptoRate.getUsdToNgnRate())
                .created_by(cryptoRate.getCreated_by())
                .build();

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "usd to ngn rate fetched successfully", response, null));
    }


    //@Transactional
    private DepositAddressResponse ensureDepositAddressForChainPerUser(UUID userId, BlockchainType chain) {
        // 1. Check if deposit address already exists
        Optional<DepositAddress> existing = depositAddressRepository.findByUserIdAndChain(userId, chain.name());
        if (existing.isPresent()) {

            logger.info("Deposit address");

            return DepositAddressResponse.builder()
                    .created(false) // critical for check, false here means that deposit address for this chain did not get created because it already exist
                    .build();
        }

        // 2. Handle Solana separately
        if (chain == BlockchainType.SOLANA) {
            DepositAddressResponse sol = deriveSolanaDepositAddress();
            DepositAddress da = new DepositAddress();
            da.setUserId(userId);
            da.setChain(chain.name());
            da.setAddress(sol.getAddress());
            da.setPrivateKey(sol.getPrivateKey());
            da.setMnemonic(sol.getMnemonic());
            depositAddressRepository.save(da);

            //subscribe address for incoming events
            subscriptionService.ensureIncomingSubscriptions(chain, sol.getAddress());

            return DepositAddressResponse.builder()
                    .created(true) // critical for check : true here means that deposit address creation for the user per this blockchain is created succesfully
                    .userId(userId)
                    .address(da.getAddress())
                    .build();
        }

        // 3. Load master wallet for chain
        MasterWallet masterWallet = masterWalletRepository.findByBlockchainType(chain.name())
                .orElseThrow(() -> new ResourceNotFoundException("Master wallet not found for " + chain));

        // 4. Get or init cursor
        AddressCursor cursor = addressCursorRepository.findByChain(chain.name())
                .orElseGet(() -> {
                    AddressCursor newCursor = new AddressCursor();
                    newCursor.setChain(chain.name());
                    newCursor.setNextIndex(0L);
                    return addressCursorRepository.save(newCursor);
                });

        long index = cursor.getNextIndex();

        // 5. Derive address from xpub
        String address = deriveDepositAddressFromXpub(chain, masterWallet, index);

        // 6. Persist new deposit address
        DepositAddress da = new DepositAddress();
        da.setUserId(userId);
        da.setChain(chain.name());
        da.setAddressIndex(index);
        da.setAddress(address);
        depositAddressRepository.save(da);

        // 7. Increment cursor
        cursor.setNextIndex(index + 1);
        addressCursorRepository.save(cursor);

        // subscribe the address for incoming events
        subscriptionService.ensureIncomingSubscriptions(chain, address);


        return DepositAddressResponse.builder()
                .userId(userId)
                .chain(chain.name())
                .address(address)
                .addressIndex(index)
                .created(true)
                .build();
    }


    private String deriveDepositAddressFromXpub(BlockchainType blockchainType, MasterWallet masterWallet, long index){
        String uriPath = getUriPathForDepositAddressGenerationFromXpub(blockchainType, masterWallet, index);

        DepositAddressResponse response = tatumWebClient.get()
                .uri(uriPath)
                .retrieve()
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class)
                                .map(msg -> new RuntimeException("Provider error " + r.statusCode() + ": " + msg)))
                .bodyToMono(DepositAddressResponse.class)
                .block();

        if (response == null || response.getAddress().isBlank()){
            logger.error("wallet address not returned from tatum --->>> error");
            throw new IllegalStateException("Empty deposit address from provider for " + blockchainType + index);
        }

        return response.getAddress();
    }

    private DepositAddressResponse deriveSolanaDepositAddress(){

        DepositAddressResponse response = tatumWebClient.get()
                .uri("/v3/solana/wallet")
                .retrieve()
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class)
                                .map(msg -> new RuntimeException("Provider error " + r.statusCode() + ": " + msg)))
                .bodyToMono(DepositAddressResponse.class)
                .block();

        if (response == null || response.getAddress().isBlank()){
            logger.error("wallet address for solana not returned from tatum --->>> error");
            throw new IllegalStateException("Empty deposit address from provider for solana");
        }

        return DepositAddressResponse.builder()
                .address(response.getAddress())
                .privateKey(response.getPrivateKey())
                .mnemonic(response.getMnemonic())
                .build();
    }

    private String getUriPathForDepositAddressGenerationFromXpub(BlockchainType blockchainType, MasterWallet masterWallet, long index){
        // Adjust to the exact Tatum v3 endpoints you use
        return switch (blockchainType) {
            case BITCOIN  -> "/v3/bitcoin/address/"  + masterWallet.getXpub() + "/" + index;
            case ETHEREUM -> "/v3/ethereum/address/" + masterWallet.getXpub() + "/" + index;
            case BSC      -> "/v3/bsc/address/"      + masterWallet.getXpub() + "/" + index;
            case TRON     -> "/v3/tron/address/"     + masterWallet.getXpub() + "/" + index;
            default-> throw new IllegalArgumentException("Unsupported blockchain type: " + blockchainType);
        };
    }



    private String getUriPathForBlockchain(BlockchainType blockchainType) {
        return switch (blockchainType) {
            case BITCOIN -> "/bitcoin/wallet";
            case BSC -> "/bsc/wallet";
            case ETHEREUM -> "/ethereum/wallet?testnetType=ethereum-sepolia";
            case TRON -> "/tron/wallet";
            case SOLANA -> null;
            default -> throw new IllegalArgumentException("Unsupported blockchain type: " + blockchainType);
        };
    }


}
