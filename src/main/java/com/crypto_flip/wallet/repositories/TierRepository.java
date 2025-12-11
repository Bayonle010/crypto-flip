package com.crypto_flip.wallet.repositories;

import com.bayfi.wallet.entity.Tier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TierRepository extends JpaRepository<Tier, UUID> {
    Optional<Tier> findByLevel(int level);
    List<Tier> findAllByOrderByLevelAsc();
}
