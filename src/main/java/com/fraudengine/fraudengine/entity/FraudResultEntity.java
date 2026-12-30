package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fraud_results")
@Getter @Setter @NoArgsConstructor
public class FraudResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable=false) private UUID transactionId;
    @Column(nullable=false) private int score;
    @Column(nullable=false) private String decision;
    @Column(nullable=false, length=4000) private String explanation;
    @Column(nullable=false) private Instant createdAt = Instant.now();
}
