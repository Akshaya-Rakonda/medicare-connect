package com.medicare.appointment.client;

import com.medicare.appointment.dto.AuthUserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-service")
public interface AuthClient {
    @GetMapping("/api/auth/users/{id}")
    AuthUserResponse getUserById(@PathVariable("id") Long id);
}