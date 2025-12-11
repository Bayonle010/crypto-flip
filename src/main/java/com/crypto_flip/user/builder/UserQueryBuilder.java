package com.crypto_flip.user.builder;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class UserQueryBuilder {
    public static String buildUsersCountQuery(List<UUID> userIds) {
        String ids = userIds.stream()
                .map(uuid -> "'" + uuid.toString() + "'")
                .collect(Collectors.joining(","));

        return "SELECT COUNT(*) FROM users WHERE user_id IN (" + ids + ")";
    }

    public static String buildFetchUsersByIdQuery(List<UUID> userIds, long offset, long limit) {
        if (userIds == null || userIds.isEmpty()){
            throw new IllegalArgumentException("Must supply at least one userId");
        }
        String ids = userIds.stream()
                .map(uuid -> "'" + uuid.toString() + "'")
                .collect(Collectors.joining(","));

        return "SELECT user_id, email, firstname, lastname, username FROM users " +
                "WHERE user_id IN (" + ids + ") " +
                "ORDER BY created_at DESC " +
                "LIMIT " + limit + " OFFSET " + offset;
    }
}
