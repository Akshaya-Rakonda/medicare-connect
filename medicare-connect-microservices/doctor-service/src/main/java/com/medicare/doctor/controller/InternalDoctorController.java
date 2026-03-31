package com.medicare.doctor.controller;

import com.medicare.doctor.dto.DoctorResponse;
import com.medicare.doctor.dto.InternalSlotResponse;
import com.medicare.doctor.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/doctors")
public class InternalDoctorController {

    private final DoctorService doctorService;

    @GetMapping("/slots/{slotId}")
    public InternalSlotResponse getSlot(@PathVariable("slotId") Long slotId) {
        return doctorService.getInternalSlot(slotId);
    }

    @GetMapping("/profiles/{profileId}")
    public DoctorResponse getProfile(@PathVariable("profileId") Long profileId) {
        return doctorService.getDoctorProfile(profileId);
    }

    @GetMapping("/profiles/by-user/{userId}")
    public DoctorResponse getProfileByUserId(@PathVariable("userId") Long userId) {
        return doctorService.getDoctorProfileByUserId(userId);
    }

    @GetMapping("/profiles")
    public List<DoctorResponse> getAllProfiles() {
        return doctorService.searchDoctors(null);
    }

    @PostMapping("/slots/{slotId}/reserve")
    public void reserveSlot(@PathVariable("slotId") Long slotId) {
        doctorService.markSlotUnavailable(slotId);
    }

    @PostMapping("/slots/{slotId}/release")
    public void releaseSlot(@PathVariable("slotId") Long slotId) {
        doctorService.markSlotAvailable(slotId);
    }

    @GetMapping("/count")
    public long countProfiles() {
        return doctorService.countProfiles();
    }
}