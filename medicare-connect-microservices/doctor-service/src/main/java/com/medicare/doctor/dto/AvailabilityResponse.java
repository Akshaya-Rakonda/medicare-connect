package com.medicare.doctor.dto;

import java.time.LocalDateTime;

public record AvailabilityResponse(Long id, LocalDateTime startTime, LocalDateTime endTime, boolean available) {}
