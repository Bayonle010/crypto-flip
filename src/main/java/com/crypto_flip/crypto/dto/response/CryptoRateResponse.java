package com.crypto_flip.crypto.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CryptoRateResponse(BigDecimal rate, UUID created_by) {
}
