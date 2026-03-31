package com.medicare.doctor.dto;

import java.math.BigDecimal;

public record DoctorProfileRequest(String specialization,
                                   String department,
                                   Integer experienceYears,
                                   String qualification,
                                   String bio,
                                   BigDecimal consultationFee,
                                   String hospitalName) {}
