package com.bankingsystem.notification.service.impl;

import com.bankingsystem.notification.model.NotificationRequest;
import com.bankingsystem.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Override
    public String sendNotification(NotificationRequest request) {

        log.info("--------------------------------------------------");
        log.info("📩 Sending Notification");
        log.info("To Account : {}", request.getToAccount());
        log.info("Message    : {}", request.getMessage());
        log.info("--------------------------------------------------");

        return "Notification sent successfully!";
    }
}
