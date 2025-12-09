package com.bankingsystem.transaction.dto;

public class BalanceUpdateRequest {

    private double amount;

    public BalanceUpdateRequest() {}

    public BalanceUpdateRequest(double amount) {
        this.amount = amount;
    }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
