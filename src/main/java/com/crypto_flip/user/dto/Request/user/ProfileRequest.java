package com.crypto_flip.user.dto.Request.user;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ProfileRequest {
    private String firstName;
    private String lastName;
    private String avatar;
    @Pattern(
            regexp = "^(\\+234|0)[789][01]\\d{8}$",
            message = "Phone number must be a valid Nigerian number"
    )
    private String phoneNumber;
}
