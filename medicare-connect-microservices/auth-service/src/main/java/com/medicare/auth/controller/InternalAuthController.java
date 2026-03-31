package com.medicare.auth.controller;

import com.medicare.auth.dto.TokenValidationResponse;
import com.medicare.auth.dto.UserSummaryResponse;
import com.medicare.auth.dto.UserListResponse;
import com.medicare.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/auth")
public class InternalAuthController {

    private final AuthService authService;

    @GetMapping("/validate")
    public TokenValidationResponse validate(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        return authService.validate(authHeader);
    }

    @GetMapping("/summary")
    public UserSummaryResponse summary() {
        return authService.summary();
    }

    @GetMapping("/users")
    public List<UserListResponse> allUsers() {
        return authService.getAllUsers();
    }
}