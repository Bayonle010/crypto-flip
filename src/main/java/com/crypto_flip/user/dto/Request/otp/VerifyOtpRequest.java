package com.crypto_flip.user.dto.Request.otp;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyOtpRequest {
    @NotBlank(message = "otp cannot be blank")
    private String otp;

    @NotBlank(message = "otp medium cannot be blank")
    private String otpMedium;

}
