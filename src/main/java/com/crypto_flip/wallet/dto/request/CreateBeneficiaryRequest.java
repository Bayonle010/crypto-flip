package com.crypto_flip.wallet.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateBeneficiaryRequest(

        @NotBlank(message = "Account name is required")
        @JsonProperty("accountName")
        String accountName,

        @NotBlank(message = "Account number is required")
        @JsonProperty("accountNumber")
        String accountNumber,

        @NotBlank(message = "Bank name is required")
        @JsonProperty("bankName")
        String bankName,

        @NotBlank(message = "Bank code is required")
        @JsonProperty("bankCode")
        String bankCode,

        @JsonProperty("bankLogoUrl")
        String bankLogoUrl
) {}
