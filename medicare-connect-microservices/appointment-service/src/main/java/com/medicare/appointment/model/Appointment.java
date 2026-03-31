package com.medicare.appointment.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorProfileId;
    private String doctorName;
    private Long availabilitySlotId;
    private LocalDateTime appointmentTime;
    @Column(length = 2000)
    private String notes;
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;
}
