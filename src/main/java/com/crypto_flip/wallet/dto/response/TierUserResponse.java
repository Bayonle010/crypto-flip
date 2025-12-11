package com.crypto_flip.wallet.dto.response;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record TierUserResponse (
     UUID id,
    String firstname,
    String lastname,
    String email,
    String username,
    String phoneNumber,
    boolean bvnVerified,
    Instant createdAt
){}

