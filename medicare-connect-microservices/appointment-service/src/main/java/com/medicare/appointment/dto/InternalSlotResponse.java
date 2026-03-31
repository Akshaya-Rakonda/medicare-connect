package com.medicare.appointment.dto;

import java.time.LocalDateTime;

public record InternalSlotResponse(Long id, Long doctorProfileId, LocalDateTime startTime, LocalDateTime endTime, boolean available) {}
