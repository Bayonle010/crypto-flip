package com.crypto_flip.authentication.service;

import com.crypto_flip.authentication.dto.RefreshTokenRequest;
import com.crypto_flip.authentication.dto.SignInRequest;
import com.crypto_flip.authentication.dto.SignUpRequest;
import com.crypto_flip.core.GenericResponse.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;

public interface AuthService {

    ResponseEntity<ApiResponse> registerUser(SignUpRequest request);

    ResponseEntity<ApiResponse> authenticateUser(SignInRequest signInRequest);

    ResponseEntity<ApiResponse> refreshToken(RefreshTokenRequest refreshTokenRequest);

    void logout(HttpServletRequest httpServletRequest);

    ResponseEntity<ApiResponse> authenticateAdmin(SignInRequest signInRequest);
    ResponseEntity<ApiResponse> refreshTokenForAdmin(RefreshTokenRequest refreshTokenRequest);


}
