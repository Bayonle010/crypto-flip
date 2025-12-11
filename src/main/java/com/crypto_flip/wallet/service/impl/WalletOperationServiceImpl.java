package com.crypto_flip.wallet.service.impl;

import com.bayfi.core.GenericResponse.ApiResponse;
import com.bayfi.core.GenericResponse.ResponseUtil;
import com.bayfi.core.exception.ResourceNotFoundException;
import com.bayfi.core.security.model.AuthenticationIdentity;
import com.bayfi.core.util.NumberUtils;
import com.bayfi.user.entity.User;
import com.bayfi.user.repositories.UserRepository;
import com.bayfi.wallet.dto.request.TierDefaults;
import com.bayfi.wallet.dto.response.UserWalletBalanceResponse;
import com.bayfi.wallet.entity.Tier;
import com.bayfi.wallet.entity.Wallet;
import com.bayfi.wallet.repositories.WalletRepository;
import com.bayfi.wallet.service.TierService;
import com.bayfi.wallet.service.WalletOperationService;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;


@Service("walletOperationService")
public class WalletOperationServiceImpl implements WalletOperationService {
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final TierService tierService;

    public WalletOperationServiceImpl(WalletRepository walletRepository, UserRepository userRepository, TierService tierService) {
        this.walletRepository = walletRepository;
        this.tierService = tierService;
        this.userRepository = userRepository;
    }

    /**
     * @param user
     * @param tier
     */
    @Override
    @Transactional
    public void createWallet(User user, Tier tier) {
        Wallet wallet = Wallet.builder()
                .balance(BigDecimal.ZERO)
                .user(user)
                .tier(tier)
                .walletRef(NumberUtils.generateAccountNumber())
                .build();
        walletRepository.save(wallet);
    }


    /**
     * @return
     */
    @Override
    public void handleCreateUserWallet(User user) {
       Tier tier1 =  tierService.ensureTierWithDefaults(1, TierDefaults.tier1(), true);
       createWallet(user, tier1);
    }



    /**
     * @param companyUser
     * @return
     */
    @Override
    public void createCompanyWallet(User companyUser) {
        Tier companyTier = tierService.ensureTierWithDefaults(0, TierDefaults.companyTier(), true);
        createWallet(companyUser, companyTier);
    }


    @Override
    public ResponseEntity<ApiResponse> fetchUserWalletBalance(AuthenticationIdentity authenticationIdentity) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId())).orElseThrow(()-> new ResourceNotFoundException("user not found"));

        Wallet wallet = walletRepository.findByUser(user).orElse(null);

        if(ObjectUtils.isEmpty(wallet)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseUtil.error(99, "Wallet not found", null, null));
        }

        UserWalletBalanceResponse response = UserWalletBalanceResponse.builder()
                .walletId(wallet.getId())
                .walletBalance(wallet.getBalance())
                .tierLevel(wallet.getTier().getLevel())
                .build();

        return ResponseEntity.status(HttpStatus.OK).body(ResponseUtil.success(0, "Wallet balance retrieved successfully", response, null));
    }

    /**
     * @param authenticationIdentity
     * @param visibility
     * @return
     */
    @Override
    public ResponseEntity<ApiResponse> handleToggleWalletBalanceVisibility(AuthenticationIdentity authenticationIdentity, Boolean visibility) {
        User user = userRepository.findById(UUID.fromString(authenticationIdentity.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Unauthorized user"));

        Wallet wallet = walletRepository.findByUser(user).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        wallet.setVisible(visibility);
        walletRepository.save(wallet);

        UserWalletBalanceResponse response = UserWalletBalanceResponse.builder()
                .walletId(wallet.getId())
                .walletBalance(wallet.getBalance())
                .visible(wallet.isVisible())
                .tierLevel(wallet.getTier().getLevel())
                .build();


        return ResponseEntity.ok(ResponseUtil.success(0, "Wallet balance visibility updated successfully",response, null)
        );
    }

    /**
     * @param userId
     * @param amountNgn
     * @param reason
     */
    @Override
    public void creditFromReward(UUID userId, BigDecimal amountNgn, String reason) {

    }

    /**
     * @param user
     * @return
     */
    @Override
    public boolean existByUser(User user) {
       return walletRepository.existsByUser(user);
    }


}
