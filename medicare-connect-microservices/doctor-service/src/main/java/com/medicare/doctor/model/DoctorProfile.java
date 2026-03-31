package com.medicare.doctor.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "doctor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    private String specialization;
    private String department;
    private Integer experienceYears;
    private String qualification;
    @Column(length = 2000)
    private String bio;
    private BigDecimal consultationFee;
    private String hospitalName;
}
