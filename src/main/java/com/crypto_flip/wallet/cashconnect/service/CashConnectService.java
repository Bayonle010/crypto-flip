package com.crypto_flip.wallet.cashconnect.service;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.wallet.cashconnect.dto.request.DisbursementCashConnectRequest;
import com.crypto_flip.wallet.cashconnect.dto.response.DisbursementResponse;
import com.crypto_flip.wallet.dto.response.BankResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface CashConnectService {
    List<BankResponse> handleFetchBankListFromProvider();
    ResponseEntity<ApiResponse> handleAccountNameLookup(String bankCode, String accountNumber, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchPoolBalance(AuthenticationIdentity authenticationIdentity);
    DisbursementResponse createDisbursement(DisbursementCashConnectRequest request);
    DisbursementResponse getDisbursementStatus(String disbursementReference);
    void refreshToken();
}
