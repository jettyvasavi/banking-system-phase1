package com.bankingsystem.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.util.Date;

@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    @Indexed(unique = true)
    private String transactionId;

    private String type;
    private double amount;
    private Date timestamp;
    private String status;

    private String sourceAccount;
    private String destinationAccount;

    public Transaction() {
    }

    // Constructor for Deposit/Withdraw
    public Transaction(String transactionId, String type, double amount, String status, String accountNumber) {
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.timestamp = new Date();
        this.status = status;
        if ("DEPOSIT".equals(type)) {
            this.destinationAccount = accountNumber;
        } else if ("WITHDRAW".equals(type)) {
            this.sourceAccount = accountNumber;
        }
    }

    // Constructor for Transfer
    public Transaction(String transactionId, double amount, String status, String sourceAccount, String destinationAccount) {
        this.transactionId = transactionId;
        this.type = "TRANSFER";
        this.amount = amount;
        this.timestamp = new Date();
        this.status = status;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSourceAccount() { return sourceAccount; }
    public void setSourceAccount(String sourceAccount) { this.sourceAccount = sourceAccount; }

    public String getDestinationAccount() { return destinationAccount; }
    public void setDestinationAccount(String destinationAccount) { this.destinationAccount = destinationAccount; }
}
