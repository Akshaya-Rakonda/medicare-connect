package com.medicare.admin.service;

import com.medicare.admin.client.AppointmentClient;
import com.medicare.admin.client.AuthClient;
import com.medicare.admin.client.DoctorClient;
import com.medicare.admin.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AuthClient authClient;
    private final AppointmentClient appointmentClient;
    private final DoctorClient doctorClient;

    public AdminDashboardResponse dashboard() {
        UserSummaryResponse users = authClient.summary();
        InternalAppointmentSummary appointments = appointmentClient.summary();
        return new AdminDashboardResponse(users.totalPatients(), users.totalDoctors(), appointments.totalAppointments(),
                appointments.bookedAppointments(), appointments.cancelledAppointments(), appointments.completedAppointments());
    }

    public List<DoctorProfileResponse> getAllDoctors() {
        return doctorClient.allProfiles();
    }

    public List<UserListResponse> getAllPatients() {
        return authClient.allUsers().stream()
                .filter(u -> "PATIENT".equals(u.role()))
                .toList();
    }

    public List<AppointmentListResponse> getRecentAppointments() {
        return appointmentClient.recentAppointments();
    }
}