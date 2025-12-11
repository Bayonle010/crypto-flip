package com.crypto_flip.crypto.repository;

import com.crypto_flip.crypto.entity.AddressCursor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressCursorRepository extends JpaRepository<AddressCursor, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AddressCursor> findByChain(String chain );
}
