package com.crypto_flip.wallet.dto.response;

import com.bayfi.wallet.enums.DisbursementStatus;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record DisbursementSuccessResponse(
        String reference,
        String providerReference,
        String processorStatusCode,
        BigDecimal amount,
        String accountNumber,
        String accountName,
        DisbursementStatus status
) {
}
