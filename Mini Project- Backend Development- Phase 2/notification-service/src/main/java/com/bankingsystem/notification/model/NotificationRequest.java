package com.bankingsystem.notification.model;

public class NotificationRequest {

    private String toAccount;
    private String message;

    public NotificationRequest() {}

    public NotificationRequest(String toAccount, String message) {
        this.toAccount = toAccount;
        this.message = message;
    }

    public String getToAccount() {
        return toAccount;
    }

    public void setToAccount(String toAccount) {
        this.toAccount = toAccount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
