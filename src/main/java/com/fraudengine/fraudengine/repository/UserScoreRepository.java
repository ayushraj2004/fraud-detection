package com.fraudengine.fraudengine.repository;

import com.fraudengine.fraudengine.entity.UserScoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserScoreRepository extends JpaRepository<UserScoreEntity, UUID> {
    Optional<UserScoreEntity> findByClientIdAndUserId(String clientId, String userId);
}
