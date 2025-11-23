package com.bankingsystem.service;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.exception.InvalidAmountException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.dto.CreateAccountRequest;
import com.bankingsystem.model.dto.TransactionRequest;
import com.bankingsystem.model.dto.TransferRequest;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    private Account mockAccount1;
    private Account mockAccount2;

    @BeforeEach
    void setUp() {
        mockAccount1 = new Account("JD1234", "John Doe");
        mockAccount1.setId("1");
        mockAccount1.setBalance(1000.0);

        mockAccount2 = new Account("AS5678", "Alice Smith");
        mockAccount2.setId("2");
        mockAccount2.setBalance(500.0);
    }


    @Test
    void testCreateAccount() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setHolderName("John Doe");

        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account created = accountService.createAccount(request);

        assertNotNull(created);
        assertEquals("John Doe", created.getHolderName());
        assertTrue(created.getAccountNumber().startsWith("JD"));
        assertEquals(0.0, created.getBalance());

        verify(accountRepository, times(1)).save(any(Account.class));
    }


    @Test
    void testGetAccount_Success() {
        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));

        Account found = accountService.getAccount("JD1234");

        assertNotNull(found);
        assertEquals("JD1234", found.getAccountNumber());
    }

    @Test
    void testGetAccount_NotFound() {
        when(accountRepository.findByAccountNumber("XXXX")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("XXXX"));
    }


    @Test
    void testDeposit_Success() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(500.0);

        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account updated = accountService.deposit("JD1234", request);

        assertEquals(1500.0, updated.getBalance());

        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testDeposit_AccountNotFound() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(500.0);

        when(accountRepository.findByAccountNumber("XXXX")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.deposit("XXXX", request));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }


    @Test
    void testWithdraw_Success() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(200.0);

        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account updated = accountService.withdraw("JD1234", request);

        assertEquals(800.0, updated.getBalance());

        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testWithdraw_InsufficientBalance() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(5000.0);

        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw("JD1234", request));

        assertEquals(1000.0, mockAccount1.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }


    @Test
    void testTransfer_Success() {
        TransferRequest request = new TransferRequest();
        request.setSourceAccount("JD1234");
        request.setDestinationAccount("AS5678");
        request.setAmount(100.0);

        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));
        when(accountRepository.findByAccountNumber("AS5678")).thenReturn(Optional.of(mockAccount2));

        String result = accountService.transfer(request);

        assertEquals("Transfer of 100.0 successful.", result);
        assertEquals(900.0, mockAccount1.getBalance());
        assertEquals(600.0, mockAccount2.getBalance());

        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransfer_SameAccount() {
        TransferRequest request = new TransferRequest();
        request.setSourceAccount("JD1234");
        request.setDestinationAccount("JD1234");
        request.setAmount(100.0);

        assertThrows(InvalidAmountException.class, () -> accountService.transfer(request));

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testTransfer_InsufficientBalance() {
        TransferRequest request = new TransferRequest();
        request.setSourceAccount("JD1234");
        request.setDestinationAccount("AS5678");
        request.setAmount(2000.0);

        when(accountRepository.findByAccountNumber("JD1234")).thenReturn(Optional.of(mockAccount1));
        when(accountRepository.findByAccountNumber("AS5678")).thenReturn(Optional.of(mockAccount2));

        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(request));

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }


    @Test
    void testGetTransactions_Success() {
        when(accountRepository.existsByAccountNumber("JD1234")).thenReturn(true);
        when(transactionRepository.findBySourceAccountOrDestinationAccount("JD1234", "JD1234"))
                .thenReturn(Arrays.asList(new Transaction(), new Transaction()));

        List<Transaction> txns = accountService.getTransactions("JD1234");

        assertEquals(2, txns.size());
    }

    @Test
    void testGetTransactions_AccountNotFound() {
        when(accountRepository.existsByAccountNumber("XXXX")).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () -> accountService.getTransactions("XXXX"));
    }
}