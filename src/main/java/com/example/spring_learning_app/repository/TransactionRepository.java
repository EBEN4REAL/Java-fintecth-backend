package com.example.spring_learning_app.repository;

import com.example.spring_learning_app.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // "Give me all transactions for this account id, newest first."
    List<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId);
}
