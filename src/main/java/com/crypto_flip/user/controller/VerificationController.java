package com.crypto_flip.user.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.user.dto.Request.otp.VerifyOtpRequest;
import com.crypto_flip.user.dto.Request.user.SignUpOtpRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
i
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;A
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "User Verification", description = "Verification APIs")
@RestController
@RequestMapping("/api/v1/auth")
public class VerificationController {
    private final SignUpVerification signUpVerification;

    public VerificationController(SignUpVerification signUpVerification) {
        this.signUpVerification = signUpVerification;
    }

    @PostMapping("/generate/otp")
    public ResponseEntity<ApiResponse> generateOtp(@RequestBody @Valid SignUpOtpRequest signUpOtpRequest){
        return signUpVerification.geneerateSignUpOtp(signUpOtpRequest);
    }


    @PostMapping("/verify/otp")
    public ResponseEntity<ApiResponse> verifyOtp(@RequestBody @Valid VerifyOtpRequest verifyOtpRequest){
        return signUpVerification.verifyOtp(verifyOtpRequest);
    }
}
