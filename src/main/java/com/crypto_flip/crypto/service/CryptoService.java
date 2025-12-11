package com.crypto_flip.crypto.service;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.crypto.dto.request.CryptoRateRequest;
import com.crypto_flip.crypto.enums.BlockchainType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface CryptoService {
    ResponseEntity<ApiResponse> handleGenerateMasterWallet(BlockchainType blockchainType);
    void handleGenerateCryptoDepositAddress(UUID userId);
    ResponseEntity<ApiResponse> handleCreateUsdToNgnRate(CryptoRateRequest cryptoRateRequest, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchLatestUsdToNgnRate();

}
