package com.example.spring_learning_app.service;

import com.example.spring_learning_app.dto.AccountResponse;
import com.example.spring_learning_app.entity.Account;
import com.example.spring_learning_app.entity.Transaction;
import com.example.spring_learning_app.entity.TransactionType;
import com.example.spring_learning_app.exception.AccountNotFoundException;
import com.example.spring_learning_app.exception.InsufficientFundsException;
import com.example.spring_learning_app.repository.AccountRepository;
import com.example.spring_learning_app.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The Service holds all business logic. Controllers call it; it calls repositories.
 * @Service tells Spring to create ONE shared instance (a "bean") and manage it.
 */
@Service
public class AccountService {

    // These are the repositories we depend on. They are FINAL and set once, in the constructor.
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    /**
     * DEPENDENCY INJECTION: Spring sees this constructor, notices it needs an
     * AccountRepository and a TransactionRepository, finds the beans it already
     * created, and passes them in automatically. We never call "new" ourselves.
     */
    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // ---------------------------------------------------------------------
    //  CREATE
    // ---------------------------------------------------------------------

    @Transactional
    public AccountResponse createAccount(String ownerName) {
        Account account = Account.builder()
                .accountNumber(generateUniqueAccountNumber())
                .ownerName(ownerName)
                .balance(BigDecimal.ZERO)       // new accounts start empty
                .createdAt(Instant.now())
                .build();

        Account saved = accountRepository.save(account);   // INSERT into DB, returns row with generated id
        return AccountResponse.from(saved);
    }

    // ---------------------------------------------------------------------
    //  READ
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber) {
        return AccountResponse.from(findAccountOrThrow(accountNumber));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)   // convert each Account -> AccountResponse
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactions(String accountNumber) {
        Account account = findAccountOrThrow(accountNumber);
        return transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId());
    }

    // ---------------------------------------------------------------------
    //  CREDIT (add money)
    // ---------------------------------------------------------------------

    @Transactional
    public AccountResponse credit(String accountNumber, BigDecimal amount, String description) {
        Account account = findAccountOrThrow(accountNumber);

        account.setBalance(account.getBalance().add(amount));   // BigDecimal.add — never use +
        accountRepository.save(account);

        recordTransaction(account, TransactionType.CREDIT, amount, description);
        return AccountResponse.from(account);
    }

    // ---------------------------------------------------------------------
    //  DEBIT (remove money)
    // ---------------------------------------------------------------------

    @Transactional
    public AccountResponse debit(String accountNumber, BigDecimal amount, String description) {
        Account account = findAccountOrThrow(accountNumber);
        ensureSufficientFunds(account, amount);

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        recordTransaction(account, TransactionType.DEBIT, amount, description);
        return AccountResponse.from(account);
    }

    // ---------------------------------------------------------------------
    //  TRANSFER (move money between two accounts, all-or-nothing)
    // ---------------------------------------------------------------------

    /**
     * @Transactional makes this whole method ONE database transaction.
     * If ANY line throws (e.g. insufficient funds, or the DB fails halfway),
     * EVERY change is rolled back. You can never debit the sender without
     * crediting the receiver. This guarantee is why banks trust @Transactional.
     */
    @Transactional
    public void transfer(String fromAccountNumber, String toAccountNumber,
                         BigDecimal amount, String description) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account from = findAccountOrThrow(fromAccountNumber);
        Account to = findAccountOrThrow(toAccountNumber);

        ensureSufficientFunds(from, amount);

        // Debit the sender...
        from.setBalance(from.getBalance().subtract(amount));
        // ...and credit the receiver.
        to.setBalance(to.getBalance().add(amount));

        accountRepository.save(from);
        accountRepository.save(to);

        recordTransaction(from, TransactionType.TRANSFER_OUT, amount,
                "Transfer to " + toAccountNumber + (description == null ? "" : " - " + description));
        recordTransaction(to, TransactionType.TRANSFER_IN, amount,
                "Transfer from " + fromAccountNumber + (description == null ? "" : " - " + description));
    }

    // ---------------------------------------------------------------------
    //  PRIVATE HELPERS (small reusable pieces, not exposed to controllers)
    // ---------------------------------------------------------------------

    private Account findAccountOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "No account found with number " + accountNumber));
    }

    private void ensureSufficientFunds(Account account, BigDecimal amount) {
        // compareTo returns a negative number if balance < amount.
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Account " + account.getAccountNumber() + " has insufficient funds");
        }
    }

    private void recordTransaction(Account account, TransactionType type,
                                   BigDecimal amount, String description) {
        Transaction tx = Transaction.builder()
                .account(account)
                .type(type)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .description(description)
                .timestamp(Instant.now())
                .build();
        transactionRepository.save(tx);
    }

    private String generateUniqueAccountNumber() {
        String candidate;
        do {
            // A random 10-digit number, e.g. "3048871920".
            candidate = String.valueOf(ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
        } while (accountRepository.existsByAccountNumber(candidate));  // retry on the rare collision
        return candidate;
    }
}
