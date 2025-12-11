package com.crypto_flip.wallet.dto.request;

import lombok.Builder;

import java.math.BigDecimal;
import java.math.RoundingMode;
@Builder
public record TierDefaults(
        String name,
        boolean active,
        boolean requiresBvnVerified,
        BigDecimal dailyDebitLimit,
        BigDecimal dailyCreditLimit,
        String requirement
) {

    public static TierDefaults tier1() {
        return new TierDefaults(
                "Tier 1",
                true,                 // default to active
                false,                 // Tier 1 does not require BVN by business rule
                BigDecimal.valueOf(1_000_000).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(50_000).setScale(2, RoundingMode.HALF_UP),
                "NONE"
        );
    }


    public static TierDefaults tier2() {
        return new TierDefaults(
                "Tier 2",
                true,                 // default to active
                true,                 // Tier 2 requires BVN by business rule
                BigDecimal.valueOf(10_000_000).setScale(2, RoundingMode.HALF_UP),
                BigDecimal.valueOf(200_000).setScale(2, RoundingMode.HALF_UP),
                "BVN_REQUIRED"
        );
    }

    public static TierDefaults companyTier(){
        BigDecimal max = new BigDecimal("9999999999999999.99"); // should be adjusted if need be.

        return TierDefaults.builder()
                .name("Company Tier")
                .active(true)
                .requiresBvnVerified(false)
                .dailyCreditLimit(max)
                .dailyDebitLimit(max)
                .requirement("NO_REQUIREMENT")
                .build();
    }


}
