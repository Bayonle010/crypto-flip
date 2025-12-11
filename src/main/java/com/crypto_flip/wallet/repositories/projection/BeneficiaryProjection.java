package com.crypto_flip.wallet.repositories.projection;

public interface BeneficiaryProjection {
    Long getId();
    String getAccountName();
    String getAccountNumber();
    String getBankName();
    String getBankCode();
    String getBankLogoUrl();
}
