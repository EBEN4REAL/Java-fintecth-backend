package com.example.spring_learning_app.controller;

import com.example.spring_learning_app.dto.AccountResponse;
import com.example.spring_learning_app.dto.AmountRequest;
import com.example.spring_learning_app.dto.CreateAccountRequest;
import com.example.spring_learning_app.dto.TransferRequest;
import com.example.spring_learning_app.entity.Transaction;
import com.example.spring_learning_app.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @RestController = this class handles HTTP requests and returns JSON.
 * @RequestMapping("/api/accounts") = every URL below starts with this prefix.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    // Same constructor injection as the service: Spring passes in the AccountService bean.
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // POST /api/accounts        -> open a new account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountResponse created = accountService.createAccount(request.ownerName());
        // 201 CREATED is the correct status for "a new resource was made".
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/accounts         -> list every account
    @GetMapping
    public List<AccountResponse> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // GET /api/accounts/{accountNumber}   -> fetch one account
    @GetMapping("/{accountNumber}")
    public AccountResponse getAccount(@PathVariable String accountNumber) {
        return accountService.getAccount(accountNumber);
    }

    // GET /api/accounts/{accountNumber}/transactions  -> statement history
    @GetMapping("/{accountNumber}/transactions")
    public List<Transaction> getTransactions(@PathVariable String accountNumber) {
        return accountService.getTransactions(accountNumber);
    }

    // POST /api/accounts/{accountNumber}/credit   -> add money
    @PostMapping("/{accountNumber}/credit")
    public AccountResponse credit(@PathVariable String accountNumber,
                                  @Valid @RequestBody AmountRequest request) {
        return accountService.credit(accountNumber, request.amount(), request.description());
    }

    // POST /api/accounts/{accountNumber}/debit    -> remove money
    @PostMapping("/{accountNumber}/debit")
    public AccountResponse debit(@PathVariable String accountNumber,
                                 @Valid @RequestBody AmountRequest request) {
        return accountService.debit(accountNumber, request.amount(), request.description());
    }

    // POST /api/accounts/transfer   -> move money between two accounts
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest request) {
        accountService.transfer(
                request.fromAccountNumber(),
                request.toAccountNumber(),
                request.amount(),
                request.description());
        return ResponseEntity.ok("Transfer completed successfully");
    }
}
