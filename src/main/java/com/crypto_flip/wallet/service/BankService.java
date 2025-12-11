package com.crypto_flip.wallet.service;

import com.bayfi.core.GenericResponse.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface BankService {
    ResponseEntity<ApiResponse> handleSearchBankByName(String query);
}
