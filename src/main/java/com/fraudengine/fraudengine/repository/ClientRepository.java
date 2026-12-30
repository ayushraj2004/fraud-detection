package com.fraudengine.fraudengine.repository;

import com.fraudengine.fraudengine.entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {
    Optional<ClientEntity> findByApiKeyHash(String apiKeyHash);
}
