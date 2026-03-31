package com.medicare.admin.dto;

public record AdminDashboardResponse(long totalPatients, long totalDoctors, long totalAppointments, long bookedAppointments, long cancelledAppointments, long completedAppointments) {}
