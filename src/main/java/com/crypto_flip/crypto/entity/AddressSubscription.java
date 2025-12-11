package com.crypto_flip.crypto.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "address_subscriptions")
public class AddressSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "address", nullable = false)
    private String address;

    @Column (name = "chain", nullable = false)
    private String chain;

    @Column(name = "subscription_type", nullable = false)
    private String subscriptionType;

    @Column(name = "subscription_id", nullable = false)
    private String subscriptionId;

    @Column(name = "webhook_url", nullable = false)
    private String webhookUrl;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

}
