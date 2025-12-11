package com.crypto_flip.wallet.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "provider_disbursement_response")
public class ProviderDisbursementResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference", nullable = false, unique = true, length = 200)
    private String reference;

    @Column(name = "response_code")
    private Integer responseCode;

    @Column(name = "processor_status_code", length = 10)
    private String processorStatusCode;

    @Column(name = "response_message")
    private String responseMessage;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "transaction_id")
    private Long transactionId;

    @Column(name = "transaction_reference")
    private String transactionReference;

    @Column(name = "beneficiary_account_number")
    private String beneficiaryAccountNumber;

    @Column(name = "beneficiary_bank_code")
    private String beneficiaryBankCode;

    @Column(name = "beneficiary_bank_name")
    private String beneficiaryBankName;

    @Column(name = "currency")
    private String currency;

    @Column(name = "transaction_value_amount", precision = 19, scale = 2)
    private BigDecimal transactionValueAmount;

    @Column(name = "transaction_fee_amount", precision = 19, scale = 2)
    private BigDecimal transactionFeeAmount;

    @Column(name = "transaction_amount", precision = 19, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "raw_payload", columnDefinition = "TEXT")
    private String rawPayload;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Version
    private Long version;
}
