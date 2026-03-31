package com.medicare.records.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MedicalRecordResponse(Long id,
                                    Long patientId,
                                    String patientName,
                                    String doctorName,
                                    Long appointmentId,
                                    LocalDate visitDate,
                                    String diagnosis,
                                    String prescription,
                                    String consultationNotes,
                                    LocalDateTime createdAt) {}