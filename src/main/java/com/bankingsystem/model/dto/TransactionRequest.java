package com.bankingsystem.model.dto;

import jakarta.validation.constraints.Positive;

public class TransactionRequest {
    @Positive(message = "Amount must be positive")
    private double amount;

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }
}
