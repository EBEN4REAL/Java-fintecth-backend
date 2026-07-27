package com.example.spring_learning_app.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * What the client must send to open an account.
 * A "record" is a compact, immutable class: this one automatically gets a
 * constructor, ownerName() accessor, equals(), hashCode(), and toString().
 *
 * @NotBlank = the field must be present and not empty/whitespace.
 * If it's blank, Spring rejects the request before our code even runs.
 */
public record CreateAccountRequest(
        @NotBlank(message = "ownerName is required")
        String ownerName
) {
}
