package com.medicare.auth.dto;

public record TokenValidationResponse(Long userId, String email, String fullName, String role, boolean valid) {}
