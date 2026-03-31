package com.medicare.auth.dto;

public record AuthResponse(Long userId, String fullName, String email, String role, String token) {}
