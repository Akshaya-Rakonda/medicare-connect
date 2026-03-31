package com.medicare.admin.dto;

public record InternalAppointmentSummary(long totalAppointments, long bookedAppointments, long cancelledAppointments, long completedAppointments) {}
