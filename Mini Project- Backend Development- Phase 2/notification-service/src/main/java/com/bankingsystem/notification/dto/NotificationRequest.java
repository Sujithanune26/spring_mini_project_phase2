package com.bankingsystem.notification.dto;

public class NotificationRequest {

    private String accountNumber;
    private String message;

    public NotificationRequest() {}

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
