package com.crypto_flip.wallet.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TierUpdateRequest(
        @NotBlank String name,
        @NotNull Boolean requiresBvnVerified,
        @NotNull @DecimalMin("0.00") BigDecimal dailyDebitLimit,
        @NotNull @DecimalMin("0.00") BigDecimal dailyCreditLimit,
        String requirement
) {
}
