package com.crypto_flip.transaction.repository;

import com.bayfi.transaction.entity.SellGiftCardTransactionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SellGiftCardTransactionLogRepository extends JpaRepository<SellGiftCardTransactionLog, Long> {
    List<SellGiftCardTransactionLog> findAllByTransactionId(String transactionId);

}
