package com.medicare.notification.dto;

public record NotificationRequest(String recipient, String channel, String subject, String message) {}
