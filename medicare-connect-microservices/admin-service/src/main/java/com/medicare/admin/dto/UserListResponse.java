package com.medicare.admin.dto;

public record UserListResponse(Long id, String fullName, String email, String phoneNumber, String role, boolean enabled) {}