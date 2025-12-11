package com.crypto_flip.transaction.entity;

import com.crypto_flip.transaction.enums.TransactionCategory;
import com.crypto_flip.transaction.enums.TransactionStatus;
import com.crypto_flip.transaction.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transactions")
@Entity
public class Transactions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "amount")
    @ColumnDefault(value = "0")
    private BigDecimal amount;

    @Column(name = "transaction_fee")
    @ColumnDefault(value = "0")
    private BigDecimal transactionFees;

    @Column(name = "description")
    private String description;

    @Column(name = "details")
    private String details;

    @Column(name = "currency")
    @ColumnDefault(value = "''")
    private String currency;

    @Column(name = "sender_id")
    @ColumnDefault(value = "''")
    private String senderId;

    @Column(name = "sender_name")
    @ColumnDefault(value = "''")
    private String senderName;

    @Column(name = "sender_account_number")
    @ColumnDefault(value = "''")
    private String senderAccountNumber;

    @Column(name = "sender_account_balance_before")
    @ColumnDefault(value = "0")
    private BigDecimal senderAccountBalanceBefore;

    @Column(name = "sender_account_balance_after")
    @ColumnDefault(value = "0")
    private BigDecimal senderAccountBalanceAfter;

    @Column(name = "receiver_id")
    @ColumnDefault(value = "''")
    private String receiverId;

    @Column(name = "receiver_name")
    @ColumnDefault(value = "''")
    private String receiverName;

    @Column(name = "receiver_account_number")
    @ColumnDefault(value = "''")
    private String receiverAccountNumber;

    @Column(name = "receiver_account_balance_before")
    @ColumnDefault(value = "0")
    private BigDecimal receiverAccountBalanceBefore;

    @Column(name = "receiver_account_balance_after")
    @ColumnDefault(value = "0")
    private BigDecimal receiverAccountBalanceAfter;

    @Column(name = "transaction_reference")
    @ColumnDefault(value = "''")
    private String transactionReference;

    @Column(name = "provider_reference")
    @ColumnDefault(value = "''")
    private String providerReference;

    @Column(name = "transaction_type")
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(name = "transaction_status")
    @Enumerated(EnumType.STRING)
    private TransactionStatus transactionStatus;

    @Column(name = "transaction_category")
    @Enumerated(EnumType.STRING)
    private TransactionCategory transactionCategory;

    @Column(name = "selling_price")
    @ColumnDefault(value = "0")
    private BigDecimal sellingPrice;

    @Column(name = "selling_currency")
    @ColumnDefault(value = "''")
    private String sellingCurrency;

    @Column(name = "buying_price")
    @ColumnDefault(value = "0")
    private BigDecimal buyingPrice;

    @Column(name = "buying_currency")
    @ColumnDefault(value = "''")
    private String buyingCurrency;

    @Column(name = "units")
    private int units;

    @Column(name = "token")
    @ColumnDefault(value = "''")
    private String token;

    @ColumnDefault(value = "false")
    @Column(name = "is_logged")
    private boolean isLogged;

}
