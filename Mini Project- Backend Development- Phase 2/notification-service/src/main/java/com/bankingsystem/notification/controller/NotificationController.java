package com.bankingsystem.notification.controller;

import com.bankingsystem.notification.model.NotificationRequest;
import com.bankingsystem.notification.service.NotificationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestBody NotificationRequest request) {

        log.info("📩 Received notification request for Account: {}", request.getToAccount());

        String response = service.sendNotification(request);

        log.info("📨 Notification processed successfully for Account: {}", request.getToAccount());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/test")
    public String test() {
        log.info("🔍 Notification Service test endpoint called.");
        return "Notification Service is working!";
    }
}


