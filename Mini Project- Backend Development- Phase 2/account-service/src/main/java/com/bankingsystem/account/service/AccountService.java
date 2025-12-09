package com.bankingsystem.account.service;

import com.bankingsystem.account.model.Account;

public interface AccountService {
    Account createAccount(String holderName);
    Account getByAccountNumber(String accountNumber);
    Account updateBalance(String accountNumber, double newBalance);
    Account updateStatus(String accountNumber, String status);
}
