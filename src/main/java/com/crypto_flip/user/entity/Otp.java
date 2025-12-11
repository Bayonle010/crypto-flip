package com.crypto_flip.user.entity;

import com.crypto_flip.user.enums.OtpEvent;
import com.crypto_flip.user.enums.UserType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "otp")
public class Otp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "token")
    @ColumnDefault(value = "''")
    private String token;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "otp_medium")
    @ColumnDefault(value = "''")
    private String otpMedium;

    @Column(name = "expired")
    @ColumnDefault(value = "false")
    private boolean expired;

    @Column(name = "expiry_time")
    private Instant expiryTime;

    @Column(name = "user_type")
    @Enumerated(EnumType.STRING)
    private UserType userType;

    @Column(name = "otp_event")
    @Enumerated(EnumType.STRING)
    @ColumnDefault(value = "'NONE'")
    private OtpEvent otpEvent;
}
