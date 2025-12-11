package com.crypto_flip.crypto.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TatumSubscriptionResponse {
    @JsonProperty("id")
    private String id;
}
