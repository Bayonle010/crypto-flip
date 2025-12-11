package com.crypto_flip.crypto.repository;

import com.crypto_flip.crypto.entity.CryptoRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CryptoRateRepository extends JpaRepository<CryptoRate, UUID> {
    Optional<CryptoRate> findTopByOrderByCreatedAtDesc();
}
