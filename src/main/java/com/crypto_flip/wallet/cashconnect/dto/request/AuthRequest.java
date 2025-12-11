package com.crypto_flip.wallet.cashconnect.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AuthRequest(
        @JsonProperty("partnerCode") String partnerCode,
        @JsonProperty("username") String username,
        @JsonProperty("password") String password
) {

}
