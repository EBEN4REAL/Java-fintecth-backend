package com.example.spring_learning_app.exception;

/**
 * Thrown when we look up an account that doesn't exist.
 * Extends RuntimeException so we don't have to declare it everywhere.
 */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
