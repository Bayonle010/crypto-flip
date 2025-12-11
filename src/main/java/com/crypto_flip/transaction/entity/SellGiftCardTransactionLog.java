package com.crypto_flip.transaction.entity;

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
@Table(name = "gift_card_transaction_log")
@Entity
public class SellGiftCardTransactionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    // ---- new fields to reflect the new request ----

    // from request
    @Column(name = "chat_transaction_id", nullable = false)
    private Long chatTransactionId;

    // single item values
    @Column(name = "unit_amount_in_dollar", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal unitAmountInDollar;

    @Column(name = "unit_amount_from_merchant", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal unitAmountFromMerchant;

    @Column(name = "unit_amount_to_user", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal unitAmountToUser;

    // quantity for this line
    @Column(name = "quantity")
    private int quantity;

    // derived per line = unitAmountToUser * quantity
    @Column(name = "line_total_to_user", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal lineTotalToUser;

    // derived per line = lineTotalFromMerchant * quantity
    @Column(name = "line_total_from_merchant", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal lineTotalFromMerChant;

    // derived per line = lineTotalInDollar * quantity
    @Column(name = "line_total_in_dollar", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal lineTotalInDollar;


    // platform profit for this line
    // (unitAmountFromMerchant - unitAmountToUser) * quantity
    @Column(name = "line_profit", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal lineProfit;

    // this will be the SAME for all rows of the same request
    @Column(name = "request_total_to_user", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal requestTotalToUser;

    @Column(name = "request_total_from_merchant", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal requestTotalFromMerchant;

    @Column(name = "request_total_in_dollar", precision = 19, scale = 2)
    @ColumnDefault("0")
    private BigDecimal requestTotalInDollar;

    // who got credited
    @Column(name = "receiver_id")
    private UUID receiverId;

    // who processed (admin)
    @Column(name = "processed_by")
    private UUID processedBy;

    // linkage to wallet/transactions
    @Column(name = "transaction_reference")
    @ColumnDefault("''")
    private String transactionReference;

    @Column(name = "transaction_id")
    @ColumnDefault("''")
    private String transactionId;
}
