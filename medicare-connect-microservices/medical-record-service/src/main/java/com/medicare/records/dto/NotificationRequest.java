package com.medicare.records.dto;

public record NotificationRequest(String recipient, String channel, String subject, String message) {}