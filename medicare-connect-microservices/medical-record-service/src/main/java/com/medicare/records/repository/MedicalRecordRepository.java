package com.medicare.records.repository;

import com.medicare.records.model.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPatientIdOrderByVisitDateDesc(Long patientId);
    boolean existsByAppointmentId(Long appointmentId);
    List<MedicalRecord> findByDoctorId(Long doctorId);
}