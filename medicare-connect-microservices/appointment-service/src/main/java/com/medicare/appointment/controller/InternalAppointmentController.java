package com.medicare.appointment.controller;

import com.medicare.appointment.dto.AppointmentResponse;
import com.medicare.appointment.dto.InternalAppointmentSummary;
import com.medicare.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/appointments")
public class InternalAppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping("/summary")
    public InternalAppointmentSummary summary() {
        return appointmentService.summary();
    }

    @GetMapping("/recent")
    public List<AppointmentResponse> recentAppointments() {
        return appointmentService.getRecentAppointments();
    }
}