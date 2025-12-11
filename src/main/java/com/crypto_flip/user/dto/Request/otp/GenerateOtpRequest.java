package com.crypto_flip.user.dto.Request.otp;


import com.crypto_flip.user.enums.OtpEvent;
import com.crypto_flip.user.enums.UserType;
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
public class GenerateOtpRequest {

    @JsonProperty("otpMedium")
    @NotBlank(message = "otp medium cannot be empty")
    private String otpMedium;

    @JsonProperty("userType")
    @NotNull(message = "userType Field Cannot Be Empty")
    private UserType userType;

    @JsonProperty("otpEvent")
    @NotNull(message = "otpEvent Field Cannot Be Empty")
    private OtpEvent otpEvent;
}
