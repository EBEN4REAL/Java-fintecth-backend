package com.example.spring_learning_app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * An Account is one row in the "accounts" table.
 * Each bank account belongs to one owner and has a running balance.
 */
@Entity                       // Tells Hibernate: this class maps to a database table.
@Table(name = "accounts")     // The table name (optional; defaults to the class name).
@Getter                       // Lombok generates getBalance(), getOwnerName(), etc.
@Setter                       // Lombok generates setBalance(...), etc.
@NoArgsConstructor            // Lombok generates a no-argument constructor (JPA REQUIRES one).
@AllArgsConstructor           // Lombok generates a constructor with every field.
@Builder                      // Lombok lets us build objects fluently: Account.builder()...build().
public class Account {

    @Id                                                 // This field is the primary key.
    @GeneratedValue(strategy = GenerationType.IDENTITY) // The DB auto-increments it (1, 2, 3...).
    private Long id;

    @Column(nullable = false, unique = true)  // A NOT NULL, UNIQUE column in SQL.
    private String accountNumber;

    @Column(nullable = false)
    private String ownerName;

    /**
     * MONEY RULE: always use BigDecimal for money, never double/float.
     * Doubles cannot represent 0.10 exactly and will silently lose cents.
     * precision = total digits, scale = digits after the decimal point.
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false, updatable = false)  // Set once at creation, never changed.
    private Instant createdAt;
}
