package com.bankingsystem.account.service;

import com.bankingsystem.account.model.Account;
import com.bankingsystem.account.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceImplTest {

    private AccountRepository repo;
    private AccountServiceImpl service;

    @BeforeEach
    void setup() {
        repo = mock(AccountRepository.class);
        service = new AccountServiceImpl(repo);
    }

    @Test
    void testCreateAccount() {
        // Mock save()
        when(repo.save(Mockito.any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account acc = service.createAccount("John");

        assertNotNull(acc);
        assertEquals("John", acc.getHolderName());
        assertEquals(0.0, acc.getBalance());
        assertEquals("ACTIVE", acc.getStatus());
    }

    @Test
    void testGetByAccountNumber() {
        Account acc = new Account();
        acc.setAccountNumber("JOH1234");
        acc.setHolderName("John");
        acc.setCreatedAt(Instant.now());

        when(repo.findByAccountNumber("JOH1234")).thenReturn(Optional.of(acc));

        Account result = service.getByAccountNumber("JOH1234");

        assertNotNull(result);
        assertEquals("John", result.getHolderName());
    }

    @Test
    void testGetByAccountNumber_NotFound() {
        when(repo.findByAccountNumber("NO123")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getByAccountNumber("NO123"));
    }

    @Test
    void testUpdateBalance() {
        Account acc = new Account();
        acc.setBalance(1000);

        when(repo.findByAccountNumber("ACC123")).thenReturn(Optional.of(acc));
        when(repo.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account updated = service.updateBalance("ACC123", 500);

        assertEquals(1500, updated.getBalance());
    }

    @Test
    void testUpdateBalance_Insufficient() {
        Account acc = new Account();
        acc.setBalance(200);

        when(repo.findByAccountNumber("ACC123")).thenReturn(Optional.of(acc));

        assertThrows(RuntimeException.class, () -> service.updateBalance("ACC123", -500));
    }
}
