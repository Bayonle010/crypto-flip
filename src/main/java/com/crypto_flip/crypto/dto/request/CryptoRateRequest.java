package com.crypto_flip.crypto.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CryptoRateRequest(
        @NotNull(message = "exchangeRate is required")
        @DecimalMin(value = "0.00", inclusive = false, message = "rate must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "Amount must be a valid decimal number with up to 2 decimal places")
        BigDecimal exchangeRate
) {
}
