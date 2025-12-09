package com.bankingsystem.notification.service;

import com.bankingsystem.notification.model.NotificationRequest;

public interface NotificationService {
    String sendNotification(NotificationRequest request);
}

