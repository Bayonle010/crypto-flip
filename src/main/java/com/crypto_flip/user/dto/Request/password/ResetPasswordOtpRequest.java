package com.crypto_flip.user.dto.Request.password;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ResetPasswordOtpRequest {
    @JsonProperty("email")
    @NotBlank(message = "email cannot be empty")
    @Email(message = "invalid email format")
    private String email;
}
