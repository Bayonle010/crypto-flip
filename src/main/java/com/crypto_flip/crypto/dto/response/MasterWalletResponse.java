package com.crypto_flip.crypto.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterWalletResponse {
    @JsonProperty("message")
    private String message;

    @JsonProperty("mnemonic")
    private String mnemonic;

    @JsonProperty("xpub")
    private String xpub;

    @JsonProperty("privateKey")
    private String privateKey;

    @JsonProperty("address")
    private String address;

    @JsonProperty("blockchain_type")
    private String blockChainType;
}
