package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "demo_clients")
@Getter @Setter @NoArgsConstructor
public class ClientEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable=false, unique=true) private String clientId;
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String apiKeyHash;
    @Column(nullable=false) private Instant createdAt = Instant.now();
}
