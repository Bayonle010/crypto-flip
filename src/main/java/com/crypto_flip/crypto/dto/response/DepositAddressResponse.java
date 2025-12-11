package com.crypto_flip.crypto.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DepositAddressResponse {
    @JsonProperty("userId")
    private UUID userId;

    @JsonProperty("chain")
    private String chain;

    @JsonProperty("address")
    private String address;

    @JsonProperty("addressIndex")
    private long addressIndex;

    @JsonProperty("created")
    private boolean created;

    @JsonProperty("mnemonic")
    private String mnemonic;

    @JsonProperty("privateKey")
    private String privateKey;


}
