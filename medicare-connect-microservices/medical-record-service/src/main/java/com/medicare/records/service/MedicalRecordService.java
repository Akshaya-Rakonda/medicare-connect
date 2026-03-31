package com.medicare.records.service;

import com.medicare.records.client.AuthClient;
import com.medicare.records.client.NotificationClient;
import com.medicare.records.dto.*;
import com.medicare.records.model.MedicalRecord;
import com.medicare.records.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AuthClient authClient;
    private final NotificationClient notificationClient;

    public MedicalRecordResponse create(Long doctorId, String doctorRole, String doctorName, MedicalRecordRequest request) {
        if (!"DOCTOR".equals(doctorRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only doctors can create medical records");
        }

        if (request.appointmentId() != null && medicalRecordRepository.existsByAppointmentId(request.appointmentId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A medical record already exists for this appointment");
        }

        AuthUserResponse patient = authClient.getUserById(request.patientId());
        MedicalRecord saved = medicalRecordRepository.save(MedicalRecord.builder()
                .patientId(request.patientId())
                .patientName(patient.fullName())
                .doctorId(doctorId)
                .doctorName(doctorName)
                .appointmentId(request.appointmentId())
                .visitDate(request.visitDate())
                .diagnosis(request.diagnosis())
                .prescription(request.prescription())
                .consultationNotes(request.consultationNotes())
                .build());

        // Send email notification to patient about new medical record
        try {
            String emailBody = """
                    <p>Dear %s,</p>
                    <p>Your doctor has added a new medical record to your account.</p>
                    <div class="info-box">
                        <p><strong>Doctor:</strong> %s</p>
                        <p><strong>Visit Date:</strong> %s</p>
                        <p><strong>Diagnosis:</strong> %s</p>
                    </div>
                    <p>To view the full details including your prescription and consultation notes, please log in to your Medicare Connect dashboard.</p>
                    <a href="http://localhost:3000" class="btn">View My Records</a>
                    """.formatted(patient.fullName(), doctorName, request.visitDate(), request.diagnosis());

            notificationClient.notify(new NotificationRequest(
                    patient.email(), "EMAIL", "New Medical Record Added by " + doctorName, emailBody));
        } catch (Exception e) {
            log.error("Failed to send medical record notification email: {}", e.getMessage());
        }

        return toResponse(saved);
    }

    public List<MedicalRecordResponse> patientRecords(Long patientId) {
        return medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId).stream().map(this::toResponse).toList();
    }

    public Set<Long> getRecordedAppointmentIds(Long doctorId) {
        return medicalRecordRepository.findByDoctorId(doctorId).stream()
                .map(MedicalRecord::getAppointmentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private MedicalRecordResponse toResponse(MedicalRecord record) {
        return new MedicalRecordResponse(
                record.getId(),
                record.getPatientId(),
                record.getPatientName(),
                record.getDoctorName(),
                record.getAppointmentId(),
                record.getVisitDate(),
                record.getDiagnosis(),
                record.getPrescription(),
                record.getConsultationNotes(),
                record.getCreatedAt());
    }
}