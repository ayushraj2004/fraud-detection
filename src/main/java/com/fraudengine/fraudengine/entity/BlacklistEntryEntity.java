package com.fraudengine.fraudengine.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="blacklist_entries", uniqueConstraints=@UniqueConstraint(columnNames={"type","blacklist_value"}))
@Getter @Setter @NoArgsConstructor
public class BlacklistEntryEntity {
    @Id @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    @Column(nullable=false) private String type;
    @Column(name="blacklist_value", nullable=false) private String value;
    private String reason;
    @Column(nullable=false) private Instant createdAt = Instant.now();
}
