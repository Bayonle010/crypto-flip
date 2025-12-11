package com.crypto_flip.user.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.user.dto.Request.password.ForgotPasswordRequest;
import com.crypto_flip.user.dto.Request.password.ResetPasswordOtpRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Password", description = "Password APIs")
@RestController
@RequestMapping("/api/v1/auth/password")
public class PasswordController {

    private final PasswordService passwordService;

    public PasswordController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    @PostMapping("/otp")
    public ResponseEntity<ApiResponse> generateResetPasswordOtp(@Valid @RequestBody ResetPasswordOtpRequest resetPasswordOtpRequest){
        return passwordService.generateResetPasswordOtp(resetPasswordOtpRequest);
    }


    @PostMapping("/reset")
    public ResponseEntity<ApiResponse> resetPassword(@Valid @RequestBody ForgotPasswordRequest resetPasswordRequest , HttpServletRequest request){
        return passwordService.resetPassword(resetPasswordRequest, request);
    }
}
