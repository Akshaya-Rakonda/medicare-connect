package com.medicare.appointment.controller;

import com.medicare.appointment.client.DoctorClient;
import com.medicare.appointment.dto.AppointmentRequest;
import com.medicare.appointment.dto.AppointmentResponse;
import com.medicare.appointment.dto.DoctorResponse;
import com.medicare.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorClient doctorClient;

    @PostMapping
    public AppointmentResponse book(@RequestHeader("X-User-Id") Long userId,
                                    @RequestHeader("X-User-Role") String role,
                                    @RequestBody AppointmentRequest request) {
        return appointmentService.bookAppointment(userId, role, request);
    }

    @GetMapping("/me")
    public List<AppointmentResponse> myAppointments(@RequestHeader("X-User-Id") Long userId,
                                                    @RequestHeader("X-User-Role") String role) {
        if ("DOCTOR".equals(role)) {
            DoctorResponse doctor = doctorClient.getProfileByUserId(userId);
            return appointmentService.getDoctorAppointmentsByProfile(doctor.doctorProfileId());
        }
        return appointmentService.getMyAppointments(userId, role);
    }

    @PutMapping("/{id}/cancel")
    public void cancel(@PathVariable("id") Long id,
                       @RequestHeader("X-User-Id") Long userId,
                       @RequestHeader("X-User-Role") String role) {
        if ("DOCTOR".equals(role)) {
            DoctorResponse doctor = doctorClient.getProfileByUserId(userId);
            appointmentService.cancel(id, doctor.doctorProfileId(), role);
            return;
        }
        appointmentService.cancel(id, userId, role);
    }

    @PutMapping("/{id}/complete")
    public void complete(@PathVariable("id") Long id,
                         @RequestHeader("X-User-Id") Long userId,
                         @RequestHeader("X-User-Role") String role) {
        if (!"DOCTOR".equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can complete appointments");
        }
        DoctorResponse doctor = doctorClient.getProfileByUserId(userId);
        appointmentService.complete(id, doctor.doctorProfileId());
    }
}