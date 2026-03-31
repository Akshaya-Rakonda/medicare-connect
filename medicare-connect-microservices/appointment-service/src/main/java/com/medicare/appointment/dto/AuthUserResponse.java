package com.medicare.appointment.dto;

public record AuthUserResponse(Long id, String fullName, String email, String phoneNumber, String role, boolean enabled) {}
