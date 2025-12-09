package com.bankingsystem.transaction.client;

import com.bankingsystem.transaction.dto.NotificationRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    Logger log = LoggerFactory.getLogger(NotificationClient.class);

    @PostMapping("/api/notifications/send")
    default void sendNotification(@RequestBody NotificationRequest request) {

        log.info("➡ Feign POST NotificationService.sendNotification accNo={} message='{}'",
                 request.getAccountNumber(), request.getMessage());

        sendNotificationFeign(request);
    }

    @PostMapping("/api/notifications/send")
    void sendNotificationFeign(@RequestBody NotificationRequest request);
}
