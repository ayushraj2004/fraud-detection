package com.fraudengine.fraudengine.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraudengine.fraudengine.entity.FraudResultEntity;
import com.fraudengine.fraudengine.entity.TransactionEntity;
import com.fraudengine.fraudengine.model.TransactionRequest;
import com.fraudengine.fraudengine.repository.BlacklistRepository;
import com.fraudengine.fraudengine.repository.FraudResultRepository;
import com.fraudengine.fraudengine.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudScoringService {
    private final TransactionRepository transactions;
    private final FraudResultRepository results;
    private final BlacklistRepository blacklist;
    private final VelocityService velocity;
    private final ObjectMapper mapper;

    public FraudScoringService(TransactionRepository transactions, FraudResultRepository results,
                               BlacklistRepository blacklist, VelocityService velocity, ObjectMapper mapper) {
        this.transactions = transactions;
        this.results = results;
        this.blacklist = blacklist;
        this.velocity = velocity;
        this.mapper = mapper;
    }

    @Transactional
    public FraudResultEntity score(TransactionRequest request) {
        TransactionEntity tx = new TransactionEntity();
        tx.setCustomerId(request.customerId());
        tx.setAmount(request.amount());
        tx.setMerchant(request.merchant());
        tx.setCountry(request.country());
        tx.setIp(request.ip());
        tx.setDeviceId(request.deviceId());
        tx.setTimestamp(request.timestamp());
        tx = transactions.save(tx);

        int score = 0;
        List<String> reasons = new ArrayList<>();
        if (request.amount().compareTo(new BigDecimal("10000")) >= 0) {
            score += 40; reasons.add("High transaction amount");
        } else if (request.amount().compareTo(new BigDecimal("1000")) >= 0) {
            score += 15; reasons.add("Elevated transaction amount");
        }
        if (!"IN".equalsIgnoreCase(request.country())) {
            score += 20; reasons.add("Unusual country");
        }
        if (request.merchant().equalsIgnoreCase("unknown")) {
            score += 10; reasons.add("Unknown merchant");
        }
        if (velocity.increment(request.customerId()) > 5) {
            score += 30; reasons.add("High transaction velocity");
        }
        if (isBlacklisted("CUSTOMER", request.customerId()) ||
            isBlacklisted("IP", request.ip()) ||
            isBlacklisted("DEVICE", request.deviceId())) {
            score += 100; reasons.add("Blacklisted customer, IP, or device");
        }
        score = Math.min(100, score);
        String decision = score < 30 ? "ALLOW" : score < 70 ? "REVIEW" : "BLOCK";
        if (reasons.isEmpty()) reasons.add("No risk rule triggered");

        FraudResultEntity result = new FraudResultEntity();
        result.setTransactionId(tx.getId());
        result.setScore(score);
        result.setDecision(decision);
        result.setExplanation(toJson(reasons));
        return results.save(result);
    }

    private boolean isBlacklisted(String type, String value) {
        return blacklist.findByTypeAndValue(type, value).isPresent();
    }

    private String toJson(List<String> reasons) {
        try {
            return mapper.writeValueAsString(reasons);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialize fraud explanations", ex);
        }
    }
}
