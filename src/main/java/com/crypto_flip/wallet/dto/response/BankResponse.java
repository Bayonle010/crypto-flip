package com.crypto_flip.wallet.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BankResponse(
        @JsonProperty("name") String name,
        @JsonProperty("bankCode") String bankCode,
        @JsonProperty("category") String category,
        @JsonProperty("bankLogoUrl") String bankLogoUrl
) {
}
