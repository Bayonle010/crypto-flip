package com.crypto_flip.transaction.repository;

import com.crypto_flip.transaction.entity.Transactions;
import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transactions, UUID> {
    @Query("""
        select t from Transactions t
         where (:category is null or t.transactionCategory = :category)
           and (:status   is null or t.transactionStatus   = :status)
           and (
                 :like is null
                 or lower(t.receiverName)         like :like
                 or lower(t.senderName)           like :like
                 or lower(t.transactionReference) like :like
                 or lower(t.providerReference)    like :like
               )
        """)
    Page<Transactions> findPage(@Param("category") TransactionCategory category,
                                @Param("status") TransactionStatus status,
                                @Param("like") String like,
                                Pageable pageable);



    @Query("""
        select t from Transactions t
         where (t.receiverId = :userId)
           and (
                 :like is null
                 or lower(t.transactionReference) like :like
                 or lower(t.providerReference)    like :like
               )
        """)
    Page<Transactions> findPageByUserAndSearch(@Param("userId") String UserId, @Param("like") String like, Pageable pageable);
}
