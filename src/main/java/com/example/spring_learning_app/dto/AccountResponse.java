package com.example.spring_learning_app.dto;

import com.example.spring_learning_app.entity.Account;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * What we send BACK to the client after any account operation.
 * Notice we choose exactly which fields to expose — nothing internal leaks.
 */
public record AccountResponse(
        Long id,
        String accountNumber,
        String ownerName,
        BigDecimal balance,
        Instant createdAt
) {
    // A small helper to convert an Account entity into this response DTO.
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}
