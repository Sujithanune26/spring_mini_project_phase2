package com.bankingsystem.account.controller;

import com.bankingsystem.account.dto.BalanceUpdateRequest;
import com.bankingsystem.account.dto.CreateAccountRequest;
import com.bankingsystem.account.model.Account;
import com.bankingsystem.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService svc;

    public AccountController(AccountService svc) { this.svc = svc; }

    @PostMapping
    public ResponseEntity<Account> create(@Valid @RequestBody CreateAccountRequest req) {
        Account a = svc.createAccount(req.getHolderName());
        return ResponseEntity.status(201).body(a);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> get(@PathVariable String accountNumber) {
        return ResponseEntity.ok(svc.getByAccountNumber(accountNumber));
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<Account> updateBalance(@PathVariable String accountNumber,
                                                 @RequestBody BalanceUpdateRequest req) {
        return ResponseEntity.ok(svc.updateBalance(accountNumber, req.getAmount()));
    }

    @PutMapping("/{accountNumber}/status")
    public ResponseEntity<Account> updateStatus(@PathVariable String accountNumber,
                                                @RequestParam String status) {
        return ResponseEntity.ok(svc.updateStatus(accountNumber, status));
    }
}

