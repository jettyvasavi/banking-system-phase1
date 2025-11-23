package com.bankingsystem.controller;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.model.dto.CreateAccountRequest;
import com.bankingsystem.model.dto.TransactionRequest;
import com.bankingsystem.model.dto.TransferRequest;
import com.bankingsystem.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    private Account mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new Account("JD1234", "John Doe");
        mockAccount.setId("1");
        mockAccount.setBalance(1000.0);
    }

    @Test
    void testCreateAccount() throws Exception {

        CreateAccountRequest request = new CreateAccountRequest();
        request.setHolderName("John Doe");

        when(accountService.createAccount(any(CreateAccountRequest.class))).thenReturn(mockAccount);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("JD1234"))
                .andExpect(jsonPath("$.holderName").value("John Doe"))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    void testGetAccount() throws Exception {

        when(accountService.getAccount("JD1234")).thenReturn(mockAccount);

        mockMvc.perform(get("/api/accounts/{accountNumber}", "JD1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("JD1234"))
                .andExpect(jsonPath("$.holderName").value("John Doe"));
    }

    @Test
    void testDeposit() throws Exception {

        TransactionRequest request = new TransactionRequest();
        request.setAmount(500.0);

        Account updatedAccount = new Account("JD1234", "John Doe");
        updatedAccount.setBalance(1500.0); // 1000 + 500

        when(accountService.deposit(eq("JD1234"), any(TransactionRequest.class))).thenReturn(updatedAccount);

        mockMvc.perform(put("/api/accounts/{accountNumber}/deposit", "JD1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    @Test
    void testWithdraw() throws Exception {

        TransactionRequest request = new TransactionRequest();
        request.setAmount(200.0);

        Account updatedAccount = new Account("JD1234", "John Doe");
        updatedAccount.setBalance(800.0); // 1000 - 200

        when(accountService.withdraw(eq("JD1234"), any(TransactionRequest.class))).thenReturn(updatedAccount);

        mockMvc.perform(put("/api/accounts/{accountNumber}/withdraw", "JD1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800.0));
    }

    @Test
    void testTransfer() throws Exception {

        TransferRequest request = new TransferRequest();
        request.setSourceAccount("JD1234");
        request.setDestinationAccount("AS5678");
        request.setAmount(100.0);

        String expectedMessage = "Transfer of 100.0 successful.";
        when(accountService.transfer(any(TransferRequest.class))).thenReturn(expectedMessage);

        mockMvc.perform(post("/api/accounts/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(expectedMessage));
    }

    @Test
    void testGetTransactions() throws Exception {

        Transaction t1 = new Transaction("TXN1", "DEPOSIT", 100.0, "SUCCESS", "JD1234");
        Transaction t2 = new Transaction("TXN2", "WITHDRAW", 50.0, "SUCCESS", "JD1234");
        List<Transaction> transactions = Arrays.asList(t1, t2);

        when(accountService.getTransactions("JD1234")).thenReturn(transactions);

        mockMvc.perform(get("/api/accounts/{accountNumber}/transactions", "JD1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].transactionId").value("TXN1"))
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[1].transactionId").value("TXN2"));
    }
}