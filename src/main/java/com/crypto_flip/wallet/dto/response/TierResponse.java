package com.crypto_flip.wallet.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Builder
public record TierResponse(
        UUID id,
        int level,
        String name,
        boolean active,
        boolean requiresBvnVerified,
        BigDecimal dailyDebitLimit,
        BigDecimal dailyCreditLimit,
        String requirement,
        String createdByEmail,
        String updatedByEmail,
        long userCount,
        Instant createdAt,
        Instant lastUpdatedAt
) {
}
