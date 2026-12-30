package com.fraudengine.fraudengine.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionRequestTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validTransactionRequestHasNoViolations() {
        TransactionRequest request = new TransactionRequest(
                "customer-123",
                new BigDecimal("125.50"),
                "Example Merchant",
                "IN",
                "203.0.113.10",
                "device-456",
                Instant.parse("2026-12-30T10:59:29Z")
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void invalidRequiredFieldsAndAmountHaveViolations() {
        TransactionRequest request = new TransactionRequest(
                "",
                BigDecimal.ZERO,
                "",
                "",
                "",
                "",
                null
        );

        Set<ConstraintViolation<TransactionRequest>> violations =
                validator.validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactlyInAnyOrder(
                        "customerId",
                        "amount",
                        "merchant",
                        "country",
                        "ip",
                        "deviceId",
                        "timestamp"
                );
    }
}
