package com.crypto_flip.wallet.cashconnect.dto.response;

public record ProviderDisbursementErrorResponse(
        String reference,
        String providerCode,
        String providerMessage
) {
}
