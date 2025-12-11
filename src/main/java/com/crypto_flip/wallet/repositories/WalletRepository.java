package com.crypto_flip.wallet.repositories;

import com.bayfi.user.entity.User;
import com.bayfi.wallet.entity.Wallet;
import com.bayfi.wallet.repositories.projection.TierIdCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    Optional<Wallet> findByUser(User user);

    Optional<Wallet> findByUserId(UUID userId);

    long countByTier_Id(UUID tierId);
    // Single grouped query -> one row per tier with counts
    @Query("""
       SELECT w.tier.id AS tierId, COUNT(w.id) AS cnt
       FROM Wallet w
       GROUP BY w.tier.id
    """)
    List<TierIdCount> countUsersGroupedByTierId();

    boolean existsByUser(User user);

}
