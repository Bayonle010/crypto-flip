package com.crypto_flip.user.component;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminBootStrapRunner implements CommandLineRunner {
    private final SuperAdminBootstrapService superAdminBootstrapService;

    public SuperAdminBootStrapRunner(SuperAdminBootstrapService superAdminBootstrapService) {
        this.superAdminBootstrapService = superAdminBootstrapService;
    }


    /**
     * @param args
     * @throws Exception
     */
    @Override
    public void run(String... args) throws Exception {
        superAdminBootstrapService.ensureSuperAdminWallet();
    }
}
