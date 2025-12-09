package com.bankingsystem.transaction.controller;

import com.bankingsystem.transaction.dto.DepositRequest;
import com.bankingsystem.transaction.dto.TransferRequest;
import com.bankingsystem.transaction.dto.WithdrawRequest;
import com.bankingsystem.transaction.model.Transaction;
import com.bankingsystem.transaction.service.TransactionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(@RequestBody DepositRequest req) {
        log.info("➡ HTTP POST /deposit accNo={} amount={}", req.getAccountNumber(), req.getAmount());
        Transaction txn = service.deposit(req.getAccountNumber(), req.getAmount());
        log.info("⬅ Deposit completed successfully");
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@RequestBody WithdrawRequest req) {
        log.info("➡ HTTP POST /withdraw accNo={} amount={}", req.getAccountNumber(), req.getAmount());
        Transaction txn = service.withdraw(req.getAccountNumber(), req.getAmount());
        log.info("⬅ Withdraw completed successfully");
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@RequestBody TransferRequest req) {
        log.info("➡ HTTP POST /transfer from={} to={} amount={}",
                req.getFromAccount(), req.getToAccount(), req.getAmount());
        Transaction txn = service.transfer(req.getFromAccount(), req.getToAccount(), req.getAmount());
        log.info("⬅ Transfer completed successfully");
        return ResponseEntity.ok(txn);
    }
}

