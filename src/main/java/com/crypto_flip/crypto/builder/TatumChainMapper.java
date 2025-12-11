package com.crypto_flip.crypto.builder;


import com.crypto_flip.crypto.enums.BlockchainType;

public class TatumChainMapper {

    public static String toTatumSymbol(BlockchainType chain){
        return switch (chain){
            case ETHEREUM -> "ETH";
            case BSC      -> "BSC";
            case TRON     -> "TRON";
            case SOLANA   -> "SOL";
            case BITCOIN  -> "BTC";
            // add others as needed
        };
    }

    public static boolean supportFungibles(BlockchainType chain){
        // Bitcoin has no fungible tokens at the protocol level
        return switch (chain){
            case ETHEREUM, BSC, TRON, SOLANA -> true;
            case BITCOIN -> false;
        };
    }
}
