package com.fraudengine.fraudengine.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraudengine.fraudengine.entity.FraudResultEntity;
import com.fraudengine.fraudengine.entity.TransactionEntity;
import com.fraudengine.fraudengine.model.TransactionRequest;
import com.fraudengine.fraudengine.repository.BlacklistRepository;
import com.fraudengine.fraudengine.repository.FraudResultRepository;
import com.fraudengine.fraudengine.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FraudScoringServiceTest {
    @Test
    void highAmountAndUnusualCountryCreatesReviewResult() {
        TransactionRepository txRepo = mock(TransactionRepository.class);
        FraudResultRepository resultRepo = mock(FraudResultRepository.class);
        BlacklistRepository blacklistRepo = mock(BlacklistRepository.class);
        VelocityService velocity = mock(VelocityService.class);
        when(txRepo.save(any())).thenAnswer(i -> {
            TransactionEntity tx = i.getArgument(0);
            tx.setId(UUID.randomUUID());
            return tx;
        });
        when(resultRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(blacklistRepo.findByTypeAndValue(any(), any())).thenReturn(Optional.empty());
        when(velocity.increment(any())).thenReturn(1L);

        FraudScoringService service = new FraudScoringService(
                txRepo, resultRepo, blacklistRepo, velocity, new ObjectMapper());
        FraudResultEntity result = service.score(new TransactionRequest(
                "customer-1", new BigDecimal("15000"), "Merchant", "US",
                "203.0.113.10", "device-1", Instant.now()));

        assertThat(result.getScore()).isEqualTo(60);
        assertThat(result.getDecision()).isEqualTo("REVIEW");
        assertThat(result.getExplanation()).contains("High transaction amount");
    }
}
