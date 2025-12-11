package com.crypto_flip.wallet.cashconnect.dto.request;

public record DisbursementCashConnectRequest(
        String disbursementReference,
        java.math.BigDecimal disbursementAmount,
        String beneficiaryAccount,
        String beneficiaryAccountName,
        String beneficiaryBankCode,
        String narration
) {
}
