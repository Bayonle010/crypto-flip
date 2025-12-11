package com.crypto_flip.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {
    @NotBlank(message = "firstname field cannot be blank")
    private String firstname;

    @NotBlank(message = "Lastname field cannot be blank")
    private String lastname;

    @NotBlank(message = "email field cannot be blank")
    @Email(message = "invalid email format")
    private String email;

    @NotBlank(message = "The username field cannot be blank")
    private String username;

    @Pattern(
            regexp = "^(\\+234|0)[789][01]\\d{8}$",
            message = "Phone number must be a valid Nigerian number"
    )
    @NotBlank(message = "phone number cannot be empty")
    private String phoneNumber;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()\\-_=+{}\\[\\]|;:'\",.<>?/`~])(?=\\S+$).{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    )
    @NotBlank(message = "password field cannot be blank")
    private String password;

    private String referralCode;


}
