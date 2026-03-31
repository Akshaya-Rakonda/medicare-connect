package com.medicare.admin.client;

import com.medicare.admin.dto.UserListResponse;
import com.medicare.admin.dto.UserSummaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthClient {
    @GetMapping("/internal/auth/summary")
    UserSummaryResponse summary();

    @GetMapping("/internal/auth/users")
    List<UserListResponse> allUsers();
}