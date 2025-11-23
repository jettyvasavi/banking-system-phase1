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
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    AccountRepository accountRepository;
    @Autowired
    TransactionRepository transactionRepository;

    private final Random random = new Random();


    public Account createAccount(@Valid CreateAccountRequest request) {
        log.info("Creating account for holder: {}", request.getHolderName());
        String accountNumber = generateAccountNumber(request.getHolderName());
        Account account = new Account(accountNumber, request.getHolderName());

        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully with number: {}", savedAccount.getAccountNumber());
        return savedAccount;
    }

    public Account getAccount(String accountNumber) {
        log.info("Fetching account: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.warn("Account not found: {}", accountNumber);
                    return new AccountNotFoundException("Account not found with number: " + accountNumber);
                });
    }

    @Transactional
    public Account deposit(String accountNumber, @Valid TransactionRequest request) {
        log.info("Processing deposit of {} for account: {}", request.getAmount(), accountNumber);

        Account account = getAccount(accountNumber);

        account.setBalance(account.getBalance() + request.getAmount());
        Account updatedAccount = accountRepository.save(account);

        logTransaction("DEPOSIT", request.getAmount(), "SUCCESS", accountNumber);
        return updatedAccount;
    }

    @Transactional
    public Account withdraw(String accountNumber, @Valid TransactionRequest request) {
        log.info("Processing withdrawal of {} for account: {}", request.getAmount(), accountNumber);

        Account account = getAccount(accountNumber);

        if (account.getBalance() < request.getAmount()) {
            log.warn("Insufficient balance for withdrawal: Account {}, Available: {}, Requested: {}",
                    accountNumber, account.getBalance(), request.getAmount());
            logTransaction("WITHDRAW", request.getAmount(), "FAILED", accountNumber);
            throw new InsufficientBalanceException("Insufficient funds. Available balance: " + account.getBalance());
        }

        account.setBalance(account.getBalance() - request.getAmount());
        Account updatedAccount = accountRepository.save(account);

        logTransaction("WITHDRAW", request.getAmount(), "SUCCESS", accountNumber);
        return updatedAccount;
    }

    @Transactional
    public String transfer(@Valid TransferRequest request) {
        log.info("Processing transfer from {} to {} of amount {}",
                request.getSourceAccount(), request.getDestinationAccount(), request.getAmount());

        if (request.getSourceAccount().equals(request.getDestinationAccount())) {
            throw new InvalidAmountException("Source and destination accounts cannot be the same.");
        }

        Account sourceAccount = getAccount(request.getSourceAccount());
        Account destinationAccount = getAccount(request.getDestinationAccount());

        if (sourceAccount.getBalance() < request.getAmount()) {
            log.warn("Transfer failed: Insufficient balance for source account: {}", sourceAccount.getAccountNumber());
            logTransaction("TRANSFER", request.getAmount(), "FAILED", request.getSourceAccount(), request.getDestinationAccount());
            throw new InsufficientBalanceException("Insufficient funds in source account.");
        }

        sourceAccount.setBalance(sourceAccount.getBalance() - request.getAmount());
        destinationAccount.setBalance(destinationAccount.getBalance() + request.getAmount());

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);

        logTransaction("TRANSFER", request.getAmount(), "SUCCESS", request.getSourceAccount(), request.getDestinationAccount());

        return "Transfer of " + request.getAmount() + " successful.";
    }

    public List<Transaction> getTransactions(String accountNumber) {
        if (!accountRepository.existsByAccountNumber(accountNumber)) {
            log.warn("Attempted to get transactions for non-existent account: {}", accountNumber);
            throw new AccountNotFoundException("Account not found with number: " + accountNumber);
        }
        log.info("Fetching all transactions for account: {}", accountNumber);
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    private void logTransaction(String type, double amount, String status, String accountNumber) {
        String txnId = generateTransactionId();
        Transaction transaction = new Transaction(txnId, type, amount, status, accountNumber);
        transactionRepository.save(transaction);
        log.info("Transaction logged: {}", txnId);
    }

    private void logTransaction(String type, double amount, String status, String source, String dest) {
        String txnId = generateTransactionId();
        Transaction transaction = new Transaction(txnId, amount, status, source, dest);
        transactionRepository.save(transaction);
        log.info("Transaction logged: {}", txnId);
    }

    private String generateTransactionId() {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        int randomSuffix = ThreadLocalRandom.current().nextInt(100, 999);
        return "TXN-" + timestamp + "-" + randomSuffix;
    }

    private String generateAccountNumber(String name) {
        String initials = Arrays.stream(name.split("\\s+"))
                .filter(s -> !s.isEmpty())
                .map(s -> String.valueOf(s.charAt(0)))
                .collect(Collectors.joining())
                .toUpperCase();
        String uniqueAccountNumber;
        do {
            int randomNumber = 1000 + random.nextInt(9000);
            uniqueAccountNumber = initials + randomNumber;
        } while (accountRepository.existsByAccountNumber(uniqueAccountNumber));
        return uniqueAccountNumber;
    }
}