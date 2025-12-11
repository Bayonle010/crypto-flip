package com.crypto_flip.wallet.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "bank")
public class Bank {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "name")
    @ColumnDefault(value = "''")
    private String name;

    @Column(name = "bank_code")
    @ColumnDefault(value = "''")
    private String bankCode;

    @Column(name = "bank_logo_url")
    @ColumnDefault(value = "''")
    private String bankLogoUrl;

    @Column(name = "category")
    private String category;

    @Column(name = "is_active")
    private boolean isActive = true;


    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
