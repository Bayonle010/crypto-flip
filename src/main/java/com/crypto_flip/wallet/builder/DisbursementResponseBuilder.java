package com.crypto_flip.wallet.builder;


import com.crypto_flip.wallet.dto.response.DisbursementSuccessResponse;
import com.crypto_flip.wallet.entity.Disbursement;

public class DisbursementResponseBuilder {
    public static DisbursementSuccessResponse toDto(Disbursement d){
        return DisbursementSuccessResponse.builder()
                .reference(d.getReference())
                .amount(d.getAmount())
                .accountNumber(d.getAccountNumber())
                .accountName(d.getAccountName())
                .processorStatusCode(d.getProcessorStatusCode())
                .status(d.getStatus())
                .build();
    }
}
