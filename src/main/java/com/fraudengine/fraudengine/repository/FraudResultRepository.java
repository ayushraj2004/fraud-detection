package com.fraudengine.fraudengine.repository;

import com.fraudengine.fraudengine.entity.FraudResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FraudResultRepository extends JpaRepository<FraudResultEntity, UUID> {
}
