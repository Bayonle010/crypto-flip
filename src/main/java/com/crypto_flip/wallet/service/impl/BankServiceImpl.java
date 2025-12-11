package com.crypto_flip.wallet.service.impl;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.GenericResponse.ResponseUtil;
import com.bayfi.wallet.builder.BankResponseBuilder;
import com.bayfi.wallet.dto.response.BankResponse;
import com.bayfi.wallet.entity.Bank;
import com.bayfi.wallet.repositories.BankRepository;
import com.bayfi.wallet.service.BankService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BankServiceImpl implements BankService {
    private final BankRepository bankRepository;

    public BankServiceImpl(BankRepository bankRepository) {
        this.bankRepository = bankRepository;
    }


    /**
     * @param query
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleSearchBankByName(String query) {
        String normalizedQuery = normalize(query);

        List<Bank> bankList = bankRepository.findByIsActiveTrueAndNameContainingIgnoreCase(normalizedQuery);

        List<BankResponse> response = bankList.stream().map(BankResponseBuilder::toDto).toList();

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "bank list fetched successfully", response, null));

    }

    private static String normalize(String q) {
        if (q == null) return "";
        String s = q.trim().replaceAll("\\s+", " ");
        return s.length() > 128 ? s.substring(0, 128) : s;
    }
}
