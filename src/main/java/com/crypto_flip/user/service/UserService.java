package com.crypto_flip.user.service;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.user.dto.Request.user.AdminRegistrationRequest;
import com.crypto_flip.user.dto.Request.user.PinRequest;
import com.crypto_flip.user.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public interface UserService {

    ResponseEntity<ApiResponse> handleRegisterAdmin(AdminRegistrationRequest request, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handlePinSetUp(PinRequest pinRequest, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleChangePin(ChangePinRequestpinRequest, AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleFetchAuthenticatedUser(AuthenticationIdentity authenticationIdentity);
    User fetchAuthenticatedUser(AuthenticationIdentity authenticationIdentity);
    void verifyAdmin(AuthenticationIdentity authenticationIdentity);
    boolean isAdmin(AuthenticationIdentity authenticationIdentity);

}
