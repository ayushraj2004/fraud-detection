package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="demo_user_scores",
       uniqueConstraints=@UniqueConstraint(columnNames={"client_id","user_id"}))
@Getter @Setter @NoArgsConstructor
public class UserScoreEntity {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(name="client_id", nullable=false) private String clientId;
    @Column(name="user_id", nullable=false) private String userId;
    @Column(nullable=false) private int score;
    @Column(nullable=false) private String decision;
    @Lob @Column(nullable=false) private String explanation;
    @Column(nullable=false) private Instant updatedAt = Instant.now();
}
