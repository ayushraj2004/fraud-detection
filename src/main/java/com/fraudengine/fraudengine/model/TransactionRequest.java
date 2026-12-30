package com.fraudengine.fraudengine.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionRequest(
        @NotBlank String customerId,
        @NotNull @Positive BigDecimal amount,
        @NotBlank @Size(max = 200) String merchant,
        @NotBlank @Size(max = 100) String country,
        @NotBlank @Size(max = 45) String ip,
        @NotBlank @Size(max = 200) String deviceId,
        @NotNull Instant timestamp
) {
}
