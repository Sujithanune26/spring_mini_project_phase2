package com.bankingsystem.account.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bankingsystem.account.model.Account;
import com.bankingsystem.account.repository.AccountRepository;
import com.bankingsystem.account.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final AccountRepository repo;

    public AccountServiceImpl(AccountRepository repo) {
        this.repo = repo;
    }

    @Override
    public Account createAccount(String holderName) {
        log.info("Starting account creation for holderName={}", holderName);

        String accNo = IdGenerator.createAccountNumber(holderName);

        Account a = new Account();
        a.setAccountNumber(accNo);
        a.setHolderName(holderName);
        a.setBalance(0.0);
        a.setStatus("ACTIVE");
        a.setCreatedAt(Instant.now());

        Account saved = repo.save(a);

        log.info("Account created successfully: accountNumber={}, holderName={}", accNo, holderName);

        return saved;
    }

    @Override
    public Account getByAccountNumber(String accountNumber) {
        log.info("Fetching account details for accountNumber={}", accountNumber);

        return repo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.error("Account not found for accountNumber={}", accountNumber);
                    return new RuntimeException("Account not found: " + accountNumber);
                });
    }

    @Override
    public Account updateBalance(String accountNumber, double amount) {

        log.info("Updating balance: accountNumber={}, amount={}", accountNumber, amount);

        Account acc = getByAccountNumber(accountNumber);

        double newBalance = acc.getBalance() + amount;

        if (newBalance < 0) {
            log.warn("Balance update failed due to insufficient funds: accountNumber={}, currentBalance={}",
                    accountNumber, acc.getBalance());
            throw new RuntimeException("Insufficient balance");
        }

        acc.setBalance(newBalance);

        Account updated = repo.save(acc);

        log.info("Balance updated successfully: accountNumber={}, newBalance={}", accountNumber, newBalance);

        return updated;
    }

    @Override
    public Account updateStatus(String accountNumber, String status) {
        log.info("Updating account status: accountNumber={}, newStatus={}", accountNumber, status);

        Account a = getByAccountNumber(accountNumber);
        a.setStatus(status);

        Account updated = repo.save(a);

        log.info("Account status updated: accountNumber={}, status={}", accountNumber, status);

        return updated;
    }
}
