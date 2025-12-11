package com.crypto_flip.wallet.cashconnect.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BankListResponse(
        @JsonProperty("name") String name,
        @JsonProperty("bankCode") String bankCode,
        @JsonProperty("category") String category,
        @JsonProperty("bankLogoUrl") String bankLogoURl // if later added
) {
}
