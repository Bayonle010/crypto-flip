package com.crypto_flip.wallet.service;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.user.entity.User;
import com.bayfi.wallet.entity.Tier;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletOperationService {
    void createWallet(User user, Tier tier);
    void handleCreateUserWallet(User user);
    void createCompanyWallet(User companyUser);
    ResponseEntity<ApiResponse> fetchUserWalletBalance(AuthenticationIdentity authenticationIdentity);
    ResponseEntity<ApiResponse> handleToggleWalletBalanceVisibility(AuthenticationIdentity authenticationIdentity, Boolean visibility);
    void creditFromReward(UUID userId, BigDecimal amountNgn, String reason);
    boolean existByUser(User user);

}
