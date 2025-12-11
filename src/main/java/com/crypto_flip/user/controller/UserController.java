package com.crypto_flip.user.controller;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.user.dto.Request.user.AdminRegistrationRequest;
import com.crypto_flip.user.dto.Request.user.ChangePasswordRequest;
import com.crypto_flip.user.dto.Request.user.ProfileRequest;
import com.crypto_flip.user.service.Impl.UserServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User", description = "User APIs")
@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserServiceImpl userService;

    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> addAdmin(@Valid  @RequestBody AdminRegistrationRequest request,
                                                @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){

        return userService.handleRegisterAdmin(request, authenticationIdentity);

    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> handleFetchUserProfile(@RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return userService.handleFetchUserProfile(authenticationIdentity);
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse> handleUpdateUserProfile(@Valid @RequestBody ProfileRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return userService.handleUpdateUserProfile(request, authenticationIdentity);
    }

    @PostMapping("/password")
    public ResponseEntity<ApiResponse> handleChangeUserPassword(ChangePasswordRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return userService.handleChangeUserPassword(request, authenticationIdentity);
    }

    @PostMapping("/pin")
    public ResponseEntity<ApiResponse> handlePinSetUp(PinRequest request, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity ){
        return userService.handlePinSetUp(request, authenticationIdentity);
    }

    @PutMapping("/pin")
    public ResponseEntity<ApiResponse> handleChangePin(ChangePinRequest changePinRequest, @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return userService.handleChangePin(changePinRequest, authenticationIdentity);
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> handleFetchAuthenticatedUserDetails(@RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return userService.handleFetchAuthenticatedUser(authenticationIdentity);
    }


}
