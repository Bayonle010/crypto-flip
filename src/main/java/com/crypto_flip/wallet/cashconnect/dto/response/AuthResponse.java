package com.crypto_flip.wallet.cashconnect.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// Top-level success envelope
@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthResponse(
        @JsonProperty("responseCode") Integer responseCode,
        @JsonProperty("processorStatusCode") String processorStatusCode,
        @JsonProperty("responseMessage") String responseMessage,
        @JsonProperty("responseTime") String responseTime,
        @JsonProperty("data") Data data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            @JsonProperty("token") String token,
            @JsonProperty("tokenType") String tokenType,
            @JsonProperty("expiredAt") Long expiredAt,
            @JsonProperty("creationDate") String creationDate,
            @JsonProperty("expiredDate") String expiredDate
    ) {}
}