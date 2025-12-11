package com.crypto_flip.wallet.builder;


import com.crypto_flip.wallet.cashconnect.dto.response.BankListResponse;
import com.crypto_flip.wallet.dto.response.BankResponse;
import com.crypto_flip.wallet.entity.Bank;

public class BankResponseBuilder {
    public static BankResponse toDto(Bank b){
        return new BankResponse(
                b.getName(),
                b.getBankCode(),
                b.getCategory(),
                b.getBankLogoUrl()
        );
    }

    public static Bank fromProvider(BankListResponse p) {
        Bank b = new Bank();
        b.setName(safe(p.name()));
        b.setBankCode(p.bankCode() == null ? "" : p.bankCode().trim());
        b.setCategory(safe(p.category()));
        b.setBankLogoUrl(safe(p.bankLogoURl()));
        b.setActive(true);
        return b;
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
