package com.crypto_flip.wallet.builder;

import com.crypto_flip.wallet.cashconnect.dto.response.AccountNameLookUpResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AccountNameLookUpBuilder {

    /** Maps provider root JSON -> AccountNameLookUpResponse (from the "data" node). */
    public static AccountNameLookUpResponse toDto(ObjectMapper om, JsonNode providerRoot) throws Exception {
        JsonNode data = providerRoot.path("data");
        if (!data.isObject()) {
            throw new IllegalStateException("Provider payload missing or invalid 'data' object");
        }
        return om.treeToValue(data, AccountNameLookUpResponse.class);
    }
}
