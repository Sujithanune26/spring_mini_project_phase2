package com.bankingsystem.transaction.service;

import com.bankingsystem.transaction.client.AccountClient;
import com.bankingsystem.transaction.client.NotificationClient;
import com.bankingsystem.transaction.dto.BalanceUpdateRequest;
import com.bankingsystem.transaction.dto.NotificationRequest;
import com.bankingsystem.transaction.model.Transaction;
import com.bankingsystem.transaction.repository.TransactionRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository repo;
    private final AccountClient accountClient;
    private final NotificationClient notifClient;

    public TransactionService(TransactionRepository repo,
                              AccountClient accountClient,
                              NotificationClient notifClient) {
        this.repo = repo;
        this.accountClient = accountClient;
        this.notifClient = notifClient;
    }

    // ===========================================
    //                  DEPOSIT
    // ===========================================
    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "depositFallback")
    public Transaction deposit(String accNo, double amount) {

        log.info("Deposit request received: account={}, amount={}", accNo, amount);

        if (amount <= 0) {
            log.error("Invalid deposit amount: {}", amount);
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        log.info("Fetching account {} from Account Service...", accNo);
        var account = accountClient.getAccount(accNo);
        if (account == null) {
            log.error("Account {} not found for deposit", accNo);
            throw new RuntimeException("Account not found: " + accNo);
        }

        log.info("Updating balance for account {} by +{}", accNo, amount);
        accountClient.updateBalance(accNo, new BalanceUpdateRequest(amount));

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("DEPOSIT");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount(accNo);

        txn = repo.save(txn);
        log.info("Deposit transaction saved: {}", txn.getTransactionId());

        sendNotification(accNo, "Your deposit of " + amount + " is successful.");

        log.info("Deposit completed successfully for account {}", accNo);
        return txn;
    }

    public Transaction depositFallback(String accNo, double amount, Throwable ex) {
        log.error("⚠ depositFallback triggered → account={} amount={} reason={}",
                accNo, amount, ex.getMessage());

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("DEPOSIT");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("FAILED");
        txn.setSourceAccount(accNo);

        return repo.save(txn);
    }

    // ===========================================
    //                  WITHDRAW
    // ===========================================
    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "withdrawFallback")
    public Transaction withdraw(String accNo, double amount) {

        log.info("Withdraw request received: accNo={}, amount={}", accNo, amount);

        if (amount <= 0) {
            log.error("Invalid withdraw amount: {}", amount);
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        log.info("Fetching account {} from Account Service...", accNo);
        var account = accountClient.getAccount(accNo);
        if (account == null) {
            log.error("Account {} not found during withdraw", accNo);
            throw new RuntimeException("Account not found: " + accNo);
        }

        if (account.getBalance() < amount) {
            log.warn("Insufficient balance for withdrawal: accNo={} currentBalance={}",
                    accNo, account.getBalance());
            throw new RuntimeException("Insufficient balance");
        }

        log.info("Updating balance for account {} by -{}", accNo, amount);
        accountClient.updateBalance(accNo, new BalanceUpdateRequest(-amount));

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("WITHDRAW");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount(accNo);

        txn = repo.save(txn);
        log.info("Withdraw transaction saved: {}", txn.getTransactionId());

        sendNotification(accNo, "Your withdrawal of " + amount + " is successful.");

        log.info("Withdrawal successful for account {}", accNo);
        return txn;
    }

    public Transaction withdrawFallback(String accNo, double amount, Throwable ex) {
        log.error("⚠ withdrawFallback → accNo={} amount={} reason={}",
                accNo, amount, ex.getMessage());

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("WITHDRAW");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("FAILED");
        txn.setSourceAccount(accNo);

        return repo.save(txn);
    }

    // ===========================================
    //                  TRANSFER
    // ===========================================
    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "transferFallback")
    public Transaction transfer(String fromAcc, String toAcc, double amount) {

        log.info("Transfer request received: from={} to={} amount={}", fromAcc, toAcc, amount);

        if (amount <= 0) {
            log.error("Invalid transfer amount: {}", amount);
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        log.info("Fetching both accounts from Account Service...");
        var source = accountClient.getAccount(fromAcc);
        var target = accountClient.getAccount(toAcc);

        if (source == null) {
            log.error("Source account {} not found", fromAcc);
            throw new RuntimeException("Source account not found");
        }
        if (target == null) {
            log.error("Destination account {} not found", toAcc);
            throw new RuntimeException("Destination account not found");
        }

        if (source.getBalance() < amount) {
            log.warn("Insufficient funds for transfer: fromAcc={} balance={}",
                    fromAcc, source.getBalance());
            throw new RuntimeException("Insufficient balance");
        }

        log.info("Updating balances: fromAccount -{}, toAccount +{}", amount, amount);
        accountClient.updateBalance(fromAcc, new BalanceUpdateRequest(-amount));
        accountClient.updateBalance(toAcc, new BalanceUpdateRequest(amount));

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("TRANSFER");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("SUCCESS");
        txn.setSourceAccount(fromAcc);
        txn.setDestinationAccount(toAcc);

        txn = repo.save(txn);
        log.info("Transfer transaction saved: {}", txn.getTransactionId());

        sendNotification(fromAcc, "You transferred " + amount + " to " + toAcc);
        sendNotification(toAcc, "You received " + amount + " from " + fromAcc);

        log.info("Transfer completed successfully: {} -> {}", fromAcc, toAcc);
        return txn;
    }

    public Transaction transferFallback(String fromAcc, String toAcc, double amount, Throwable ex) {
        log.error("⚠ transferFallback → from={} to={} amount={} reason={}",
                fromAcc, toAcc, amount, ex.getMessage());

        Transaction txn = new Transaction();
        txn.setTransactionId("TXN-" + System.currentTimeMillis());
        txn.setType("TRANSFER");
        txn.setAmount(amount);
        txn.setTimestamp(Instant.now());
        txn.setStatus("FAILED");
        txn.setSourceAccount(fromAcc);
        txn.setDestinationAccount(toAcc);

        return repo.save(txn);
    }

    // ===========================================
    //            NOTIFICATION (with CB)
    // ===========================================
    @CircuitBreaker(name = "notificationServiceCB", fallbackMethod = "notificationFallback")
    protected void sendNotification(String accNo, String message) {
        log.info("Sending notification to account {}...", accNo);
        notifClient.sendNotification(new NotificationRequest(accNo, message));
    }

    protected void notificationFallback(String accNo, String message, Throwable ex) {
        log.warn("⚠ Notification fallback → accNo={} message='{}' reason={}",
                accNo, message, ex.getMessage());
    }
}
