package com.crypto_flip.user.dto.response.user;

import com.crypto_flip.role.Role;
import com.crypto_flip.user.entity.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class UserDetailsResponse {
    private UUID id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String avatar;
    private boolean isVerified;
    private String role;
    private String userType;
    private Boolean isBalanceVisible;
    private Boolean isPinCreated;


    public static UserDetailsResponse convertUserEntityToUserDto(User user) {

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getAuthority)
                .toList();
        return UserDetailsResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .isVerified(user.isVerified())
                .isPinCreated(user.isPinCreated())
                .role(String.valueOf(roles))
                .userType(String.valueOf(user.getUserType()))
                .avatar(user.getAvatar())
                .phoneNumber(user.getPhoneNumber())
                .build();

    }

    public static UserDetailsResponse convertUserEntityToAuthenticatedUserDto(User user, Boolean isBalanceVisible) {

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getAuthority)
                .toList();
        return UserDetailsResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .isVerified(user.isVerified())
                .role(String.valueOf(roles))
                .avatar(user.getAvatar())
                .userType(String.valueOf(user.getUserType()))
                .isBalanceVisible(isBalanceVisible)
                .isPinCreated(user.isPinCreated())
                .phoneNumber(user.getPhoneNumber())
                .build();

    }
}
