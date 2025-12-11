package com.crypto_flip.wallet.controller;


import com.crypto_flip.core.GenericResponse.ApiResponse;
import com.crypto_flip.core.security.model.AuthenticationIdentity;
import com.crypto_flip.wallet.service.WalletOperationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Wallet", description = "Wallet endpoints")
@RestController
@RequestMapping("/api/v1/wallets")
@Validated
public class WalletController {
    private final WalletOperationService walletOperationService;

    public WalletController(WalletOperationService walletOperationService) {
        this.walletOperationService = walletOperationService;
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiResponse> getUserWalletBalance
            (@RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity){
        return walletOperationService.fetchUserWalletBalance(authenticationIdentity);
    }

    @PutMapping("/toggle-status")
    public ResponseEntity<ApiResponse> toggleWalletVisibility(
            @RequestAttribute("AUTH_IDENTITY") AuthenticationIdentity authenticationIdentity,
            @RequestParam boolean visibility)
    {
        return walletOperationService.handleToggleWalletBalanceVisibility(authenticationIdentity,visibility);
    }
}
