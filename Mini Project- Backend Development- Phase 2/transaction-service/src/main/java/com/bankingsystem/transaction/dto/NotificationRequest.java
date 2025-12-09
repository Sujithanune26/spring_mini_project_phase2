package com.bankingsystem.transaction.dto;

public class NotificationRequest {

    private String accountNumber;
    private String message;

    public NotificationRequest() {}

    public NotificationRequest(String accountNumber, String message) {
        this.accountNumber = accountNumber;
        this.message = message;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
