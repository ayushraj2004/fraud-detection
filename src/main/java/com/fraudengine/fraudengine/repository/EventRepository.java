package com.fraudengine.fraudengine.repository;

import com.fraudengine.fraudengine.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventRepository extends JpaRepository<EventEntity, UUID> {
}
