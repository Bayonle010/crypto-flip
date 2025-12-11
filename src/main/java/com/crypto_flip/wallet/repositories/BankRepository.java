package com.crypto_flip.wallet.repositories;

import com.bayfi.wallet.entity.Bank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BankRepository extends JpaRepository<Bank, UUID> {
    List<Bank> findAllByOrderByNameAsc();
    List<Bank> findByIsActiveTrueAndNameContainingIgnoreCase(String name);
}
