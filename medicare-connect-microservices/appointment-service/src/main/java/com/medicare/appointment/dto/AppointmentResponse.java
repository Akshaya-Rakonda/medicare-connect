package com.medicare.appointment.dto;

import java.time.LocalDateTime;

public record AppointmentResponse(Long id,
                                  Long patientId,
                                  String patientName,
                                  Long doctorProfileId,
                                  String doctorName,
                                  Long availabilitySlotId,
                                  LocalDateTime appointmentTime,
                                  String status,
                                  String notes) {}