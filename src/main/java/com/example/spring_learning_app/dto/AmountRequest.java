package com.example.spring_learning_app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Used for both credit and debit: the client just tells us an amount.
 * @Positive guarantees the amount is greater than zero, so nobody can
 * "credit -100" to secretly steal money.
 */
public record AmountRequest(
        @NotNull(message = "amount is required")
        @Positive(message = "amount must be greater than zero")
        BigDecimal amount,

        String description
) {
}
