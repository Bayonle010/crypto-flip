package com.crypto_flip.wallet.cashconnect.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DisbursementResponse(

        @JsonProperty("responseCode") Integer responseCode,
        @JsonProperty("processorStatusCode") String processorStatusCode,
        @JsonProperty("responseMessage") String responseMessage,
        @JsonProperty("responseTime") String responseTime,
        @JsonProperty("data") Data data
){

    public record Data(
            Long transactionId,
            String transactionStatus,
            String processorCode,
            String beneficiaryAccountName,
            String beneficiaryAccountNumber,
            String beneficiaryBankCode,
            String beneficiaryBankName,
            String beneficiaryAccountId,
            String customerReference,
            String sessionId,
            String transactionReference,
            String transactionAmount,
            String transactionValueAmount,
            String transactionFeeAmount,
            String currency,
            String narration,
            String transactionStartDate,
            String transactionEndDate,
            String sourceAccountNumber,
            String sourceAccountName,
            String  sourceBankCode,
            String  sourceBankName
    ) {
    }
}

