package com.medicare.gateway.dto;

public record TokenValidationResponse(Long userId, String email, String fullName, String role, boolean valid) {
}
