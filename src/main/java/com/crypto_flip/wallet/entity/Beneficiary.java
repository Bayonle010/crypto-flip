package com.crypto_flip.wallet.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "beneficiary")
public class Beneficiary {

    @Id
    @EqualsAndHashCode.Include()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "account_name")
    @ColumnDefault(value = "''")
    private String accountName;

    @Column(name = "account_number")
    @ColumnDefault(value = "''")
    private String accountNumber;

    @Column(name = "bank_name")
    @ColumnDefault(value = "''")
    private String bankName;

    @Column(name = "bank_code")
    @ColumnDefault(value = "''")
    private String bankCode;

    @Column(name = "bank_logo_url")
    @ColumnDefault(value = "''")
    private String bankLogoUrl;
}
