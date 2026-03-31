package com.medicare.auth.dto;

import com.medicare.auth.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterRequest(
        @NotBlank String fullName,
        @Email String email,
        @NotBlank String password,
        @NotBlank String phoneNumber,
        @NotNull Role role
) {}
