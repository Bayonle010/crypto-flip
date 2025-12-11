package com.crypto_flip.wallet.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

// what your API consumer posts to your endpoint
public record DisbursementInitiateRequest(
        @Pattern(regexp = "\\d{4}", message = "PIN must be 4 digits")
        String pin,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotBlank
        String accountNumber,

        @NotBlank
        String accountName,

        @NotBlank
        String bankCode
) {}