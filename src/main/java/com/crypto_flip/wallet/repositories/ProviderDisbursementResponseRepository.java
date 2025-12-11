package com.crypto_flip.wallet.repositories;

import com.bayfi.wallet.entity.ProviderDisbursementResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProviderDisbursementResponseRepository
        extends JpaRepository<ProviderDisbursementResponse, UUID> {

    Optional<ProviderDisbursementResponse> findByReference(String reference);
}
