package com.crypto_flip.authentication.controller;

import com.crypto_flip.authentication.dto.RefreshTokenRequest;
import com.crypto_flip.authentication.dto.SignInRequest;
import com.crypto_flip.authentication.dto.SignUpRequest;
import com.crypto_flip.authentication.service.impl.AuthServiceImpl;
import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.wallet.cashconnect.service.impl.CashConnectServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "Auth APIs")
@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {

    private final AuthServiceImpl authService;

    public AuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }


    @Operation(
            summary = "Register a new user",
            description = """
        Creates a new user account with the following required fields:

        - **firstname**: Must not be blank.
        - **lastname**: Must not be blank.
        - **email**: Must be a valid email format and cannot be blank.
        - **username**: Must not be blank.
        - **password**: Must meet strict security requirements.

        **Password Requirements**:
        - Minimum of 8 characters.
        - Must contain at least:
            - One uppercase letter,
            - One lowercase letter,
            - One digit,
            - One special character (e.g., @#$%^&+=!).
        - Must not contain any whitespace.

        On successful registration, the user can log in through the `/login` endpoint to receive authentication tokens.
    """
    )
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ApiResponse> registerUser(@RequestBody @Valid SignUpRequest request){
         return authService.registerUser(request);
    }



    @Operation(
            summary = "Authenticate a user",
            description = """
        Authenticates a user with email and password.\s
        On successful authentication, two tokens are returned:
       \s
        - **Access Token**: Valid for 15 minutes. Used for accessing secured endpoints.
        - **Refresh Token**: Valid for 24 hours. Can be used to obtain a new access token without requiring the user to log in again.
       \s
        **Note**: The access token should be sent in the `Authorization` header as `Bearer <accessToken>` when accessing protected resources.
   \s"""
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> authenticateUser(@RequestBody @Valid SignInRequest signInRequest){
         return authService.authenticateUser(signInRequest);
    }



    @Operation(
            summary = "Generate a new access token",
            description = """
        Uses a valid refresh token to generate a new short-lived access token.
       \s
        - **New Access Token**: Expires in 15 minutes.
        - This endpoint should be called whenever the current access token expires to maintain a seamless user experience.
       \s
        **Headers**:
        - The refresh token must be passed in the `Authorization` header as `Bearer <refresh_token>`.
       \s
        **Note**: If the refresh token has expired or has been revoked (e.g., after logout), a new access token will not be issued.
   \s"""
    )
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request){
        return  authService.refreshToken(request);
    }



    @Operation(
            summary = "Sign out a user from the application",
            description = """
        Logs the user out by revoking their refresh token.
       \s
        - This endpoint expects a valid **Access Token** in the `Authorization` header (as `Bearer <token>`).
        - Alternatively, a **Refresh Token** can also be used — in this case, the refresh token will be marked as expired and revoked, and cannot be reused to generate new access tokens.
       \s
        **Behavior**:
        - All active refresh tokens for the user will be revoked, ending all sessions.
        - Once logged out, the user must log in again to receive new tokens.
       \s
        **Security Note**: Always ensure tokens are securely stored and transmitted over HTTPS.
   \s"""
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletRequest request){

        authService.logout(request);

        return new ResponseEntity<>(ResponseUtil.success(
                HttpStatus.OK.value(), "user logged out successfully", null, null
        ), HttpStatus.OK);
    }



}

