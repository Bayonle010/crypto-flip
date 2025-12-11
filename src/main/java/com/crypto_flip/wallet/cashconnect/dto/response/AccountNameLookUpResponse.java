package com.crypto_flip.wallet.cashconnect.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AccountNameLookUpResponse(
        @JsonProperty("bankCode") String bankCode,
        @JsonProperty("bankName") String bankName,
        @JsonProperty("accountNumber") String accountNumber,
        @JsonProperty("accountName") String accountName,
        @JsonProperty("accountStatus") String accountStatus
) {
}
