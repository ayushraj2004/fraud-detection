package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fraud_transactions")
@Getter @Setter @NoArgsConstructor
public class TransactionEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable=false) private String customerId;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal amount;
    @Column(nullable=false) private String merchant;
    @Column(nullable=false) private String country;
    @Column(nullable=false) private String ip;
    @Column(nullable=false) private String deviceId;
    @Column(nullable=false) private Instant timestamp;
    @Column(nullable=false) private Instant createdAt = Instant.now();
}
