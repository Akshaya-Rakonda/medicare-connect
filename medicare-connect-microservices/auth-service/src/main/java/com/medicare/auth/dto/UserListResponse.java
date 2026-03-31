package com.medicare.auth.dto;

public record UserListResponse(Long id, String fullName, String email, String phoneNumber, String role, boolean enabled) {}