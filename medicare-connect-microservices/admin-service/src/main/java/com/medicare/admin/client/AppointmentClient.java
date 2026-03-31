package com.medicare.admin.client;

import com.medicare.admin.dto.AppointmentListResponse;
import com.medicare.admin.dto.InternalAppointmentSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "appointment-service")
public interface AppointmentClient {
    @GetMapping("/internal/appointments/summary")
    InternalAppointmentSummary summary();

    @GetMapping("/internal/appointments/recent")
    List<AppointmentListResponse> recentAppointments();
}