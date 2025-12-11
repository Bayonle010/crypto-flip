package com.crypto_flip.crypto.repository;

import com.crypto_flip.crypto.entity.DepositAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepositAddressRepository  extends JpaRepository<DepositAddress, UUID> {


    Optional<DepositAddress> findByUserIdAndChain(UUID userId, String name);
}
