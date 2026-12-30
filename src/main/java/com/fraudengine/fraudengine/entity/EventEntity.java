package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "demo_events")
@Getter @Setter @NoArgsConstructor
public class EventEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable=false) private String clientId;
    @Column(nullable=false) private String userId;
    @Column(nullable=false) private String type;
    @Lob @Column(nullable=false) private String metadata;
    @Column(nullable=false) private Instant timestamp = Instant.now();
}
