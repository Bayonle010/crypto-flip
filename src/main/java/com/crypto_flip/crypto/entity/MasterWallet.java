package com.crypto_flip.crypto.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Table(name = "master_wallets")
@Entity
public class MasterWallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "blockchain_type", nullable = false)
    private String blockchainType; //e.g "BTC", "ETH", "SOL"

    @Column(name = "xpub")
    private String xpub;

    @Column(name = "address")
    private String address;

    @Column(name = "private_key")
    private String privateKey; // MUST BE ENCRYPTED (used jasypt)

    private String mnemonic; // MUST BE ENCRYPTED (used jasypt)

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;


}
