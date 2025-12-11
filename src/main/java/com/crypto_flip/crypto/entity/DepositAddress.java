package com.crypto_flip.crypto.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Table(name = "deposit_address")
@Entity
public class DepositAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "chain", nullable = false)
    private String chain;

    @Column(name = "address_index")
    private Long addressIndex;

    @Column(name = "address", nullable = false)
    private String address;


    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "mnemonic")
    private String mnemonic;

    @Column(name = "private_key")
    private String privateKey;
}
