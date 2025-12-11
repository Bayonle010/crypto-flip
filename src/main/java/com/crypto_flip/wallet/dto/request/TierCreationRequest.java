package com.crypto_flip.wallet.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;

import java.math.BigDecimal;

public record TierCreationRequest(
        @NotBlank
        String name,

        @Min(1)
        int level,

        @NotNull
        Boolean requiresBvnVerified,

        @NonNull
        BigDecimal dailyCreditLimit,

        @NonNull
        BigDecimal dailyDebitLimit,

        @NotBlank
        String requirement




) {
}
