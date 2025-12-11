package com.crypto_flip.user.dto.Request.otp;


import com.crypto_flip.user.enums.OtpEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerifyOtpEventRequest {

    @JsonProperty("otp")
    @NotBlank(message = "otp value cannot be empty")
    private String otp;

    @NotBlank(message = "otp medium is required")
    private String otpMedium;

    @JsonProperty("otpEvent")
    @NotNull(message = "otpEvent Field Cannot Be Empty")
    private OtpEvent otpEvent;
}
