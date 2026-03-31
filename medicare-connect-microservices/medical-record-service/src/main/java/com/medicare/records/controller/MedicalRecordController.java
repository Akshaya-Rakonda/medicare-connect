package com.medicare.records.controller;

import com.medicare.records.dto.MedicalRecordRequest;
import com.medicare.records.dto.MedicalRecordResponse;
import com.medicare.records.service.MedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @PostMapping
    public MedicalRecordResponse create(@RequestHeader("X-User-Id") Long userId,
                                        @RequestHeader("X-User-Role") String role,
                                        @RequestHeader("X-User-Name") String doctorName,
                                        @RequestBody MedicalRecordRequest request) {
        return medicalRecordService.create(userId, role, doctorName, request);
    }

    @GetMapping
    public List<MedicalRecordResponse> myRecords(@RequestHeader("X-User-Id") Long userId,
                                                 @RequestHeader("X-User-Role") String role) {
        if (!"PATIENT".equals(role)) {
            return List.of();
        }
        return medicalRecordService.patientRecords(userId);
    }

    @GetMapping("/recorded-appointments")
    public Set<Long> recordedAppointments(@RequestHeader("X-User-Id") Long userId,
                                          @RequestHeader("X-User-Role") String role) {
        if (!"DOCTOR".equals(role)) {
            return Set.of();
        }
        return medicalRecordService.getRecordedAppointmentIds(userId);
    }
}