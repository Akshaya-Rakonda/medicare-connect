package com.medicare.appointment.dto;

public record InternalAppointmentSummary(long totalAppointments, long bookedAppointments, long cancelledAppointments, long completedAppointments) {}
