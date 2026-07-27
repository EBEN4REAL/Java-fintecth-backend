package com.example.spring_learning_app.exception;

/**
 * Thrown when an account tries to spend more money than it has.
 */
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
