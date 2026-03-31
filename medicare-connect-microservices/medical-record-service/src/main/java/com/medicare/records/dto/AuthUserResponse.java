package com.medicare.records.dto;

public record AuthUserResponse(Long id, String fullName, String email, String phoneNumber, String role, boolean enabled) {}
