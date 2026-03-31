package com.medicare.doctor.controller;

import com.medicare.doctor.dto.*;
import com.medicare.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public List<DoctorResponse> getDoctors(@RequestParam(value = "query", required = false) String query) {
        return doctorService.searchDoctors(query);
    }

    @GetMapping("/{doctorProfileId}/slots")
    public List<AvailabilityResponse> getSlots(@PathVariable("doctorProfileId") Long doctorProfileId) {
        return doctorService.getSlots(doctorProfileId);
    }

    // ===== NEW: GET endpoint so the frontend can fetch the logged-in doctor's profile =====
    @GetMapping("/me/profile")
    public DoctorResponse getMyProfile(@RequestHeader("X-User-Id") Long userId,
                                       @RequestHeader("X-User-Role") String role) {
        if (!"DOCTOR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can view profile");
        }
        return doctorService.getDoctorProfileByUserId(userId);
    }

    @PutMapping("/me/profile")
    @ResponseStatus(HttpStatus.OK)
    public DoctorResponse upsertProfile(@RequestHeader("X-User-Id") Long userId,
                                        @RequestHeader("X-User-Role") String role,
                                        @RequestBody DoctorProfileRequest request) {
        if (!"DOCTOR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can update profile");
        }
        return doctorService.upsertProfile(userId, request);
    }

    @PostMapping("/me/slots")
    public AvailabilityResponse addSlot(@RequestHeader("X-User-Id") Long userId,
                                        @RequestHeader("X-User-Role") String role,
                                        @RequestBody AvailabilityRequest request) {
        if (!"DOCTOR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can add slots");
        }
        return doctorService.addSlot(userId, request);
    }
}