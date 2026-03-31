package com.medicare.appointment.dto;

public record NotificationRequest(String recipient, String channel, String subject, String message) {}
