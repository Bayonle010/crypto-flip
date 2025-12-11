package com.crypto_flip.wallet.entity;

import com.bayfi.wallet.enums.DisbursementStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "disbursement")
public class Disbursement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference", nullable = false, unique = true)
    private String reference;

    /**
     * This is the raw idempotency key as sent by the client (normalized, e.g. lowercase UUID).
     * Also unique, to give us client-side idempotency.
     */
    @Column(name = "client_idempotency_key", nullable = false, unique = true, length = 200)
    private String clientIdempotencyKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Column(name = "bank_code", nullable = false, length = 20)
    private String bankCode;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "narration", length = 255)
    private String narration;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private DisbursementStatus status;

    // provider echoes
    @Column(name = "provider_tx_reference")
    private String providerTransactionReference;

    @Column(name = "provider_tx_id")
    private Long providerTransactionId;

    @Column(name = "provider_session_id")
    private String providerSessionId;

    @Column(name = "processor_status_code", length = 10)
    private String processorStatusCode;

    @Column(name = "provider_response_code")
    private Integer providerResponseCode;

    @Column(name = "provider_raw", columnDefinition = "TEXT")
    private String providerRaw;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;
}
