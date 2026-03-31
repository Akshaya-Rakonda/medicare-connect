package com.medicare.admin.dto;

import java.time.LocalDateTime;

public record AppointmentListResponse(Long id, Long patientId, String patientName, Long doctorProfileId,
                                      String doctorName, Long availabilitySlotId, LocalDateTime appointmentTime,
                                      String status, String notes) {}