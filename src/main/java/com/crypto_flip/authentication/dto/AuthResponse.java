package com.crypto_flip.authentication.dto;

import com.crypto_flip.user.dto.response.user.UserDetailsResponse;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private UserDetailsResponse userDetailsResponse;

    @Builder.Default
    private boolean requireLogout = false;

    @Builder.Default
    private boolean require2Fa = false;
}
