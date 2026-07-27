package com.example.spring_learning_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Moving money from one account to another.
 * We identify accounts by their public accountNumber (not the internal DB id).
 */
public record TransferRequest(
        @NotBlank(message = "fromAccountNumber is required")
        String fromAccountNumber,

        @NotBlank(message = "toAccountNumber is required")
        String toAccountNumber,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be greater than zero")
        BigDecimal amount,

        String description
) {
}
