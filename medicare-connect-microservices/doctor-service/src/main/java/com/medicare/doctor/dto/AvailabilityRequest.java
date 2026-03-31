package com.medicare.doctor.dto;

import java.time.LocalDateTime;

public record AvailabilityRequest(LocalDateTime startTime, LocalDateTime endTime) {}
