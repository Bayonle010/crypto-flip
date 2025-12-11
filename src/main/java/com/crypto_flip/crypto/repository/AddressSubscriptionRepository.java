package com.crypto_flip.crypto.repository;

import com.crypto_flip.crypto.entity.AddressSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AddressSubscriptionRepository extends JpaRepository<AddressSubscription, UUID> {
    boolean existsByAddressAndChainAndSubscriptionType(String address, String chain, String subscriptionType);
    Optional<AddressSubscription> findByAddressAndChainAndSubscriptionType(String address, String chain, String subscriptionType);
}
