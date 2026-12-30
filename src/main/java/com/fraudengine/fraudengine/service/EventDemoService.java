package com.fraudengine.fraudengine.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraudengine.fraudengine.entity.ClientEntity;
import com.fraudengine.fraudengine.entity.EventEntity;
import com.fraudengine.fraudengine.entity.UserScoreEntity;
import com.fraudengine.fraudengine.repository.ClientRepository;
import com.fraudengine.fraudengine.repository.EventRepository;
import com.fraudengine.fraudengine.repository.UserScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class EventDemoService {
    private final ClientRepository clients;
    private final EventRepository events;
    private final UserScoreRepository scores;
    private final VelocityService velocity;
    private final ObjectMapper mapper;

    public EventDemoService(ClientRepository clients, EventRepository events,
                            UserScoreRepository scores, VelocityService velocity,
                            ObjectMapper mapper) {
        this.clients = clients;
        this.events = events;
        this.scores = scores;
        this.velocity = velocity;
        this.mapper = mapper;
    }

    @Transactional
    public Registration register(String name) {
        String clientId = "cli_" + UUID.randomUUID().toString().replace("-", "");
        String apiKey = "fe_" + UUID.randomUUID().toString().replace("-", "");
        ClientEntity client = new ClientEntity();
        client.setClientId(clientId);
        client.setName(name);
        client.setApiKeyHash(hash(apiKey));
        clients.save(client);
        return new Registration(clientId, apiKey);
    }

    @Transactional
    public UserScoreEntity submit(String apiKey, String userId, String type, JsonNode metadata) {
        ClientEntity client = authenticate(apiKey);
        EventEntity event = new EventEntity();
        event.setClientId(client.getClientId());
        event.setUserId(userId);
        event.setType(type);
        event.setMetadata(metadata.toString());
        events.save(event);

        int score = 0;
        List<String> reasons = new ArrayList<>();
        if ("payment".equalsIgnoreCase(type)) {
            score += 10; reasons.add("Payment event");
        }
        JsonNode amountNode = metadata.path("amount");
        if (amountNode.isNumber() &&
            amountNode.decimalValue().compareTo(java.math.BigDecimal.valueOf(10000)) >= 0) {
            score += 40; reasons.add("High event amount");
        }
        if (metadata.path("country").isTextual() &&
            !"IN".equalsIgnoreCase(metadata.path("country").asText())) {
            score += 20; reasons.add("Unusual country");
        }
        if (metadata.path("suspicious").asBoolean(false)) {
            score += 50; reasons.add("Suspicious metadata flag");
        }
        if (velocity.incrementKey("fraud:event:" + client.getClientId() + ":" + userId) > 5) {
            score += 30; reasons.add("High event velocity");
        }
        score = Math.min(100, score);
        String decision = score < 30 ? "ALLOW" : score < 70 ? "REVIEW" : "BLOCK";
        if (reasons.isEmpty()) reasons.add("No risk rule triggered");

        UserScoreEntity result = scores.findByClientIdAndUserId(client.getClientId(), userId)
                .orElseGet(UserScoreEntity::new);
        result.setClientId(client.getClientId());
        result.setUserId(userId);
        result.setScore(score);
        result.setDecision(decision);
        try {
            result.setExplanation(mapper.writeValueAsString(reasons));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not serialize event score explanation", ex);
        }
        result.setUpdatedAt(Instant.now());
        return scores.save(result);
    }

    public UserScoreEntity score(String apiKey, String userId) {
        ClientEntity client = authenticate(apiKey);
        return scores.findByClientIdAndUserId(client.getClientId(), userId)
                .orElseThrow(() -> new IllegalArgumentException("No score for user"));
    }

    private ClientEntity authenticate(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("X-API-Key is required");
        }
        return clients.findByApiKeyHash(hash(apiKey))
                .orElseThrow(() -> new IllegalArgumentException("Invalid API key"));
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    public record Registration(String clientId, String apiKey) {
    }
}
