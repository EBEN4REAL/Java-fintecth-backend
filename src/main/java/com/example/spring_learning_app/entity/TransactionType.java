package com.example.spring_learning_app.entity;

/**
 * An enum is a fixed set of allowed values.
 * A transaction can only ever be one of these four kinds.
 */
public enum TransactionType {
    CREDIT,        // Money added directly (e.g. a deposit).
    DEBIT,         // Money removed directly (e.g. a withdrawal).
    TRANSFER_IN,   // Money received from another account.
    TRANSFER_OUT   // Money sent to another account.
}
