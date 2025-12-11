package com.crypto_flip.wallet.service;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.wallet.dto.request.DisbursementInitiateRequest;
import org.springframework.http.ResponseEntity;

public interface PaymentService {
    ResponseEntity<ApiResponse> disburse(DisbursementInitiateRequest request, AuthenticationIdentity authIdentity, String idempotencyKey);
    ResponseEntity<ApiResponse> reconcileDisbursementByReference(String reference);
    ResponseEntity<ApiResponse> handleFetchBankList(AuthenticationIdentity authenticationIdentity);
}
