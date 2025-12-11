package com.crypto_flip.authentication.token.service;

import com.bayfi.user.entity.User;
import org.springframework.stereotype.Service;

@Service
public interface TokenService {
    void saveRefreshToken(User user, String refreshToken);

    void revokeAllUserTokens(User user);

    boolean isRefreshTokenValid(String rawToken, User user);

    void deleteExpiredTokens();


}
