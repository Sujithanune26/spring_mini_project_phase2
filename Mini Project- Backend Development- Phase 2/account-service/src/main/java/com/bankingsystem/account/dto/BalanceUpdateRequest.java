package com.bankingsystem.account.dto;

public class BalanceUpdateRequest {
    private double amount;
    public BalanceUpdateRequest() {}
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
