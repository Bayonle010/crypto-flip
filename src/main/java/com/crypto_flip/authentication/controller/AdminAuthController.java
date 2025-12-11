package com.crypto_flip.authentication.controller;

import com.crypto_flip.authentication.dto.RefreshTokenRequest;
import com.crypto_flip.authentication.dto.SignInRequest;
import com.crypto_flip.authentication.service.impl.AuthServiceImpl;
import com.crypto_flip.core.GenericResponse.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin Auth", description = "access token valid for 10 minutes and refresh token valid for 1 hour")
@RestController
@RequestMapping("/api/v1/auth/admin")
public class AdminAuthController {

    private final AuthServiceImpl authService;


    public AdminAuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> authenticateAdmin(@RequestBody @Valid SignInRequest signInRequest){
        return authService.authenticateAdmin(signInRequest);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse> refreshTokenForAdmin(@RequestBody @Valid RefreshTokenRequest refreshTokenRequest){
        return authService.refreshTokenForAdmin(refreshTokenRequest);
    }
}
