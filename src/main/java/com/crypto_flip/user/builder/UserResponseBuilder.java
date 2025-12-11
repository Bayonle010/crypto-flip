package com.crypto_flip.user.builder;


import com.crypto_flip.user.dto.response.user.UserDetailsResponse;
import com.crypto_flip.user.entity.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserResponseBuilder {

    public static List<UserDetailsResponse> buildUserDetailsResponses(List<Object[]> userObjects) {
        List<UserDetailsResponse> responses = new ArrayList<>();

        for (Object[] row : userObjects) {
            UserDetailsResponse user = UserDetailsResponse.builder()
                    .id((UUID) row[0])
                    .email((String) row[1])
                    .firstName((String) row[2])
                    .lastName((String) row[3])
                    .username((String) row[4])
                    .build();
            responses.add(user);
        }

        return responses;
    }

    public static UserDetailsResponse toDto(User user){
        return UserDetailsResponse.builder()
                .firstName(user.getFirstname())
                .lastName(user.getLastname())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .avatar(user.getAvatar())
                .build();
    }
}
