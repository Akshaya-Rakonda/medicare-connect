package com.medicare.records.dto;

import java.time.LocalDate;

public record MedicalRecordRequest(Long patientId,
                                   Long appointmentId,
                                   LocalDate visitDate,
                                   String diagnosis,
                                   String prescription,
                                   String consultationNotes) {}