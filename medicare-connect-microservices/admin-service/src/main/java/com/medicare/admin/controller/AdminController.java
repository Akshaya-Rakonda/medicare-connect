package com.medicare.admin.controller;

import com.medicare.admin.dto.*;
import com.medicare.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard(@RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access only");
        }
        return adminService.dashboard();
    }

    @GetMapping("/doctors")
    public List<DoctorProfileResponse> doctors(@RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access only");
        }
        return adminService.getAllDoctors();
    }

    @GetMapping("/patients")
    public List<UserListResponse> patients(@RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access only");
        }
        return adminService.getAllPatients();
    }

    @GetMapping("/appointments")
    public List<AppointmentListResponse> appointments(@RequestHeader("X-User-Role") String role) {
        if (!"ADMIN".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access only");
        }
        return adminService.getRecentAppointments();
    }
}