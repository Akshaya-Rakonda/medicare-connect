package com.medicare.doctor.dto;

import java.math.BigDecimal;

public record DoctorResponse(Long doctorProfileId,
                             Long userId,
                             String doctorName,
                             String email,
                             String specialization,
                             String department,
                             Integer experienceYears,
                             String qualification,
                             String bio,
                             BigDecimal consultationFee,
                             String hospitalName) {}
