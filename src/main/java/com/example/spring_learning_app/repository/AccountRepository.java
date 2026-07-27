package com.example.spring_learning_app.repository;

import com.example.spring_learning_app.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * By extending JpaRepository<Account, Long> we get, for FREE:
 *   save(account), findById(id), findAll(), deleteById(id), count(), and more.
 * The <Account, Long> means: this repo manages Account entities whose id type is Long.
 *
 * We add ONE custom finder below. Spring Data reads the METHOD NAME and
 * writes the SQL for us: "findByAccountNumber" -> WHERE account_number = ?
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);
}
