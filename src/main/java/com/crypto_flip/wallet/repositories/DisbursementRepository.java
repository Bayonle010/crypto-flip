// src/main/java/com/bayfi/wallet/repositories/DisbursementRepository.java
package com.crypto_flip.wallet.repositories;

import com.bayfi.wallet.entity.Disbursement;
import com.bayfi.wallet.enums.DisbursementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisbursementRepository extends JpaRepository<Disbursement, UUID> {

    Optional<Disbursement> findByReference(String reference);

    Optional<Disbursement> findByClientIdempotencyKey(String clientIdempotencyKey);

    @Query("""
        select coalesce(sum(d.amount), 0)
        from Disbursement d
        where d.wallet.id = :walletId
          and d.status = :status
          and d.createdAt >= :start and d.createdAt < :end
    """)
    BigDecimal sumByWalletAndStatusAndDay(@Param("walletId") UUID walletId,
                                          @Param("status") DisbursementStatus status,
                                          @Param("start") Instant start,
                                          @Param("end") Instant end);

    default BigDecimal sumSuccessfulForWalletAndDay(UUID walletId, Instant start, Instant end) {
        return sumByWalletAndStatusAndDay(walletId, DisbursementStatus.SUCCESS, start, end);
    }

    List<Disbursement> findTop200ByStatusInOrderByCreatedAtAsc(Collection<DisbursementStatus> statuses);
}
