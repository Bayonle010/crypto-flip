package com.crypto_flip.wallet.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Tier {
    @Id
    @EqualsAndHashCode.Include()
    @GeneratedValue(strategy = GenerationType.UUID)

    @Column(name = "id")
    private UUID id;


    @Column(name = "level", unique = true)
    private int level; //1 = base Tier

    @Column(name = "name", unique = true)
    private String name;

    // toggle availability
    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "requires_bvn_verified")
    private boolean requiresBvnVerified = false;

    @Column(name = "daily_debit_limit")
    @ColumnDefault("0.00")
    private BigDecimal dailyDebitLimit = BigDecimal.ZERO;

    @Column(name = "daily_credit_limit")
    @ColumnDefault("0.00")
    private BigDecimal dailyCreditLimit = BigDecimal.ZERO;

    //e.g BVN required
    @Column(name = "requirement")
    private String requirement;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "last_updated_at")
    private Instant lastUpdatedAt;

    @Column(name = "created_by_email")
    private String createdByEmail;

    @Column(name = "updated_by_email")
    private String updatedByEmail;

    @Version
    private Long version;
}
