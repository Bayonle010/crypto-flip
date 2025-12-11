package com.crypto_flip.transaction.enums;

import java.util.Arrays;

public enum TransactionCategory {

    BUY_GIFT_CARD ("Buy Gift card"),
    SELL_GIFT_CARD ("Sell Gift card"),
    BUY_CRYPTO ("Buy crypto"),
    SELL_CRYPTO ("Sell crypto"),
    AIRTIME ("Airtime"),
    FUND_WALLET ("Fund wallet"),
    WALLET_WITHDRAWAL ("Wallet withdrawal"),
    DATA ("Data"),
    CABLE_TV ("Cable Tv"),
    REWARD_BONUS("Reward Bonus");

    private final String description;

    TransactionCategory(String description) {
        this.description = description;
    }

    public String getDescription(){return description;}

    public static TransactionCategory fromString(String value){
        if (value == null || value.equalsIgnoreCase("all")) return null;

        for (TransactionCategory category : TransactionCategory.values()) {
            if (category.name().equalsIgnoreCase(value.trim())) {
                return category;
            }
        }

        throw new IllegalArgumentException("Invalid category: " + value +
                ". Valid values are: " + Arrays.toString(TransactionCategory.values()));


    }
}
