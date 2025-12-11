package com.crypto_flip.crypto.repository;

import com.crypto_flip.crypto.entity.MasterWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MasterWalletRepository extends JpaRepository<MasterWallet, UUID> {
    Optional<MasterWallet> findByBlockchainType(String blockchainType);
}
