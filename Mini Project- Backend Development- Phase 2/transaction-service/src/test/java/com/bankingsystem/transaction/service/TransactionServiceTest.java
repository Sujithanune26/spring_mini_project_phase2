package com.bankingsystem.transaction.service;

import com.bankingsystem.transaction.client.AccountClient;
import com.bankingsystem.transaction.client.NotificationClient;
import com.bankingsystem.transaction.dto.AccountDto;
import com.bankingsystem.transaction.dto.BalanceUpdateRequest;
import com.bankingsystem.transaction.dto.NotificationRequest;
import com.bankingsystem.transaction.model.Transaction;
import com.bankingsystem.transaction.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {

    private TransactionRepository repo;
    private AccountClient accountClient;
    private NotificationClient notificationClient;

    private TransactionService service;

    @BeforeEach
    void setup() {
        repo = mock(TransactionRepository.class);
        accountClient = mock(AccountClient.class);
        notificationClient = mock(NotificationClient.class);

        service = new TransactionService(repo, accountClient, notificationClient);
    }


    // =============================
    //         DEPOSIT TEST
    // =============================
    @Test
    void testDepositSuccess() {

        AccountDto dto = new AccountDto();
        dto.setAccountNumber("ACC1");
        dto.setHolderName("John");
        dto.setBalance(500);

        when(accountClient.getAccount("ACC1")).thenReturn(dto);
        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.deposit("ACC1", 200);

        assertEquals("ACC1", t.getSourceAccount());
        assertEquals("DEPOSIT", t.getType());
        assertEquals(200, t.getAmount());
        assertEquals("SUCCESS", t.getStatus());

        verify(accountClient).updateBalance(eq("ACC1"), any(BalanceUpdateRequest.class));
        verify(notificationClient).sendNotification(any(NotificationRequest.class));
    }


    // =============================
    //       DEPOSIT FALLBACK
    // =============================
    @Test
    void testDepositFallback() {

        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.depositFallback("ACC1", 200, new Throwable("fallback"));

        assertEquals("FAILED", t.getStatus());
        assertEquals("DEPOSIT", t.getType());
        assertEquals("ACC1", t.getSourceAccount());
    }


    // =============================
    //        WITHDRAW TEST
    // =============================
    @Test
    void testWithdrawSuccess() {

        AccountDto dto = new AccountDto();
        dto.setAccountNumber("ACC1");
        dto.setBalance(800);

        when(accountClient.getAccount("ACC1")).thenReturn(dto);
        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.withdraw("ACC1", 300);

        assertEquals("WITHDRAW", t.getType());
        assertEquals(300, t.getAmount());
        assertEquals("SUCCESS", t.getStatus());

        verify(accountClient).updateBalance(eq("ACC1"), any(BalanceUpdateRequest.class));
    }


    // =============================
    //     WITHDRAW FALLBACK
    // =============================
    @Test
    void testWithdrawFallback() {

        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.withdrawFallback("ACC1", 100, new Throwable("Error"));

        assertEquals("FAILED", t.getStatus());
        assertEquals("WITHDRAW", t.getType());
        assertEquals("ACC1", t.getSourceAccount());
    }


    // =============================
    //        TRANSFER TEST
    // =============================
    @Test
    void testTransferSuccess() {

        AccountDto src = new AccountDto();
        src.setAccountNumber("ACC1");
        src.setBalance(1000);

        AccountDto dest = new AccountDto();
        dest.setAccountNumber("ACC2");
        dest.setBalance(500);

        when(accountClient.getAccount("ACC1")).thenReturn(src);
        when(accountClient.getAccount("ACC2")).thenReturn(dest);
        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.transfer("ACC1", "ACC2", 200);

        assertEquals("TRANSFER", t.getType());
        assertEquals(200, t.getAmount());
        assertEquals("ACC1", t.getSourceAccount());
        assertEquals("ACC2", t.getDestinationAccount());

        verify(accountClient, times(1)).updateBalance(eq("ACC1"), any(BalanceUpdateRequest.class));
        verify(accountClient, times(1)).updateBalance(eq("ACC2"), any(BalanceUpdateRequest.class));

        verify(notificationClient, times(2)).sendNotification(any(NotificationRequest.class));
    }


    // =============================
    //     TRANSFER FALLBACK
    // =============================
    @Test
    void testTransferFallback() {

        when(repo.save(any(Transaction.class)))
                .thenAnswer(i -> i.getArgument(0));

        Transaction t = service.transferFallback("ACC1", "ACC2", 200, new Throwable());

        assertEquals("FAILED", t.getStatus());
        assertEquals("TRANSFER", t.getType());
        assertEquals("ACC1", t.getSourceAccount());
        assertEquals("ACC2", t.getDestinationAccount());
    }
}

