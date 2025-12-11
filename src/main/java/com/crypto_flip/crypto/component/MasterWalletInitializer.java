package com.crypto_flip.crypto.component;

import com.crypto_flip.crypto.enums.BlockchainType;
import com.crypto_flip.crypto.service.CryptoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MasterWalletInitializer implements CommandLineRunner {

    private final static Logger logger = LoggerFactory.getLogger(MasterWalletInitializer.class);
    private final CryptoService cryptoService;

    public MasterWalletInitializer(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    /**
     * @param args
     * @throws Exception
     */
    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing wallets for all supported blockchains ....");

        for (BlockchainType blockchainType : BlockchainType.values()){
            try {
                if (blockchainType == BlockchainType.SOLANA){
                    continue;
                }

                var response = cryptoService.handleGenerateMasterWallet(blockchainType);
                if (response.getBody() != null) {
                    logger.info("Init {} → {}", blockchainType, response.getBody().getMessage());
                } else {
                    logger.warn("Init {} returned empty response body", blockchainType);
                }
            } catch (Exception e) {
                logger.error("Failed to generate wallet for {}: {}", blockchainType, e.getMessage());
            }
        }

        logger.info("Master wallet initialization completed.");

    }
}
