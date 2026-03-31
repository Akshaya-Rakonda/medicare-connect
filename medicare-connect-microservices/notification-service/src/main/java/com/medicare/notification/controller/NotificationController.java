package com.medicare.notification.controller;

import com.medicare.notification.dto.NotificationRequest;
import com.medicare.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/notifications")
public class NotificationController {

    private final EmailService emailService;

    @PostMapping
    public void notify(@RequestBody NotificationRequest request) {
        log.info("Notification => recipient={}, channel={}, subject={}", request.recipient(), request.channel(), request.subject());

        if ("EMAIL".equalsIgnoreCase(request.channel())) {
            String html = emailService.buildEmailTemplate(request.subject(), request.message());
            emailService.sendEmail(request.recipient(), request.subject(), html);
        } else {
            log.warn("Unsupported notification channel: {}", request.channel());
        }
    }
}