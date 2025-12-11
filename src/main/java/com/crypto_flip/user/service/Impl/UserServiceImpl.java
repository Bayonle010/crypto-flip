package com.crypto_flip.user.service.Impl;

import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.GenericResponse.ResponseUtil;
import com.crypto_flip.core.exception.AccessDeniedException;
import com.crypto_flip.core.exception.ResourceNotFoundException;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.role.RoleRepository;
import com.crypto_flip.user.dto.Request.user.PinRequest;
import com.crypto_flip.user.dto.response.user.UserDetailsResponse;
import com.crypto_flip.user.entity.User;
import com.crypto_flip.user.repositories.UserRepository;
import com.crypto_flip.user.service.UserService;
import com.crypto_flip.wallet.repositories.WalletRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final static Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final WalletRepository walletRepository;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, RoleRepository roleRepository, WalletRepository walletRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
        this.walletRepository = walletRepository;
    }



    /**
     * @param authenticationIdentity 
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchUserProfile(AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new ResourceNotFoundException("Unauthorized user"));
        UserDetailsResponse userInfo = UserDetailsResponse.convertUserEntityToUserDto(authenticatedUser);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "User profile fetched successfully", userInfo, null));
    }



    /**
     * @param pinRequest 
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handlePinSetUp(PinRequest pinRequest, AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new ResourceNotFoundException("user not found"));

        String hashedPin = passwordEncoder.encode(pinRequest.pin());
        user.setPinHash(hashedPin);
        user.setPinCreated(true);

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Pin set successfully", "", null));
    }

    /**
     * @param changePinRequest
     * @param authenticationIdentity
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleChangePin(ChangePinRequest changePinRequest, AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        if(!passwordEncoder.matches(changePinRequest.oldPin(), authenticatedUser.getPinHash())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ResponseUtil.error(99, "Incorrect Pin", null, null ));
        }

        String latestPin = passwordEncoder.encode(changePinRequest.newPin());

        authenticatedUser.setPassword(latestPin);

        userRepository.save(authenticatedUser);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "PIN changed successfully", "", null ));
    }

    /**
     * @param authenticationIdentity 
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleFetchAuthenticatedUser(AuthenticationIdentity authenticationIdentity) {
        User authenticatedUser = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new InvalidCredentialException("Unauthorized user"));
        if (ObjectUtils.isEmpty(authenticatedUser)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "User not found", null, null));
        }

        Wallet wallet = walletRepository.findByUser(authenticatedUser).orElse(null);
        Boolean isBalanceHidden = wallet != null ? wallet.isVisible() : null;
        UserDetailsResponse userInfo = UserDetailsResponse.convertUserEntityToAuthenticatedUserDto(authenticatedUser, isBalanceHidden);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Authenticated user details fetched",  userInfo, null));
    }



    public User fetchAuthenticatedUser(AuthenticationIdentity authenticationIdentity){
        return userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new ResourceNotFoundException("user not found"));
    }

    /**
     * @param authenticationIdentity
     */
    @Override
    public void verifyAdmin(AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getUserType().equals(UserType.ADMIN)) {
            throw new AccessDeniedException("Access denied: User is not an admin");
        }
    }

    public boolean isAdmin(AuthenticationIdentity authenticationIdentity) {
        try {
            verifyAdmin(authenticationIdentity); // reuse logic
            return true;
        } catch (AccessDeniedException ex) {
            return false;
        }
    }



}
