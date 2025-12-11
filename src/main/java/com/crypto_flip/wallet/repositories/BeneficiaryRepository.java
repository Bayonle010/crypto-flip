package com.crypto_flip.wallet.repositories;

import com.bayfi.wallet.entity.Beneficiary;
import com.bayfi.wallet.repositories.projection.BeneficiaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    Optional<Object> findByUserIdAndAccountNumberAndBankNameIgnoreCase(String id, String accountNumber, String bankName);

    // JPQL projection (portable across DBs)
    @Query("""
        select b.id as id,
               b.accountName as accountName,
               b.accountNumber as accountNumber,
               b.bankName as bankName,
               b.bankCode as bankCode,
               b.bankLogoUrl as bankLogoUrl
        from Beneficiary b
        where b.userId = :userId
        """)
    List<BeneficiaryProjection> findAllByUserIdProjected(@Param("userId") String userId);

}
