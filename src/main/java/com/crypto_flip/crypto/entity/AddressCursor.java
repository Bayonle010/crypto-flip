package com.crypto_flip.crypto.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "address_cursor")
public class AddressCursor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "chain", unique = true, nullable = false)
    private String chain;

    @Column(name = "next_index", nullable = false)
    private Long nextIndex;

    // Enables optimistic locking to prevent duplicate allocation on races
    @Version
    private Integer version;
}
