package com.crypto_flip.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SignInRequest {

    @NotBlank(message = "email field cannot be blank")
    @NotNull(message = "email field cannot be null")
    @Email(message = "invalid email format")
    private String email;

    @NotNull(message = "email field cannot be null")
    @NotBlank(message = "password field cannot be blank")
    private String password;
}
