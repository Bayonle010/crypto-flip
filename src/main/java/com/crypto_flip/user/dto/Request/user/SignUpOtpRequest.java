package com.crypto_flip.user.dto.Request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SignUpOtpRequest {
    @NotBlank(message = "email cannot be empty")
    @Email(message = "invalid email format")
    private String email;
}
