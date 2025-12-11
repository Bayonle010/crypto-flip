package com.crypto_flip.wallet.dto.response;

public record BeneficiaryResponse(
        Long id,
        String accountName,
        String accountNumber,
        String bankName,
        String bankCode,
        String bankLogoUrl
) {

}
