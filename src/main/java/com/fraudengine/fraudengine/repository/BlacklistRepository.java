package com.fraudengine.fraudengine.repository;

import com.fraudengine.fraudengine.entity.BlacklistEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BlacklistRepository extends JpaRepository<BlacklistEntryEntity, UUID> {
    Optional<BlacklistEntryEntity> findByTypeAndValue(String type, String value);
}
