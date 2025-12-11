package com.crypto_flip.wallet.builder;


import com.crypto_flip.user.entity.User;
import com.crypto_flip.wallet.dto.response.TierResponse;
import com.crypto_flip.wallet.dto.response.TierUserResponse;
import com.crypto_flip.wallet.entity.Tier;
import com.crypto_flip.wallet.repositories.projection.TierIdCount;

import java.util.*;

public class TierResponseBuilder {
    public static TierResponse toDto(Tier t, long userCount) {
        return TierResponse.builder()
                .id(t.getId())
                .level(t.getLevel())
                .name(t.getName())
                .active(t.isActive())
                .requiresBvnVerified(t.isRequiresBvnVerified())
                .dailyCreditLimit(t.getDailyCreditLimit())
                .dailyDebitLimit(t.getDailyDebitLimit())
                .createdByEmail(t.getCreatedByEmail())
                .updatedByEmail(t.getUpdatedByEmail())
                .userCount(userCount)
                .createdAt(t.getCreatedAt())
                .lastUpdatedAt(t.getLastUpdatedAt())
                .build();
    }



    /** Build map: tierId -> count (using type-safe projection) */
    public static Map<UUID, Long> toCountMap(List<TierIdCount> rows) {
        if (rows == null || rows.isEmpty()) return Collections.emptyMap();
        Map<UUID, Long> map = new HashMap<>(rows.size());
        for (TierIdCount r : rows) {
            map.put(r.getTierId(), r.getCnt());
        }
        return map;
    }

    /** List mapping with counts */
    public static List<TierResponse> toDtoList(List<Tier> tiers, Map<UUID, Long> countMap) {
        if (tiers == null || tiers.isEmpty()) return List.of();
        List<TierResponse> out = new ArrayList<>(tiers.size());
        for (Tier t : tiers) {
            long c = countMap.getOrDefault(t.getId(), 0L);
            out.add(toDto(t, c));
        }
        return out;
    }

    public static TierUserResponse toDto(User u) {
        return TierUserResponse.builder()
                .id(u.getId())
                .firstname(u.getFirstname())
                .lastname(u.getLastname())
                .email(u.getEmail())
                .username(u.getUsername())
                .phoneNumber(u.getPhoneNumber())
                .bvnVerified(u.isBvnVerified())
                .createdAt(u.getCreatedAt())
                .build();
    }


}
