package com.crypto_flip.user.dto.Request.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminRegistrationRequest {

    @NotBlank(message = "firstName field cannot be blank")
    @JsonProperty("firstName")
    private String firstName;

    @NotBlank(message = "lastName field cannot be blank")
    @JsonProperty("lastName")
    private String lastName;

    @NotBlank(message = "email field cannot be blank")
    @Email(message = "invalid email format")
    private String email;

    @NotBlank(message = "baseRole field cannot be empty")
    @JsonProperty("baseRole")
    private String baseRole;

    @Pattern(
            regexp = "^(\\+234|0)[789][01]\\d{8}$",
            message = "Phone number must be a valid Nigerian number"
    )
    @NotBlank(message = "phone number cannot be empty")
    private String phoneNumber;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    )
    private String password;
}
