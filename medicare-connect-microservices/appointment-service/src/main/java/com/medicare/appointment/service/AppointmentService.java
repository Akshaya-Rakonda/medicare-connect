package com.medicare.appointment.service;

import com.medicare.appointment.client.AuthClient;
import com.medicare.appointment.client.DoctorClient;
import com.medicare.appointment.client.NotificationClient;
import com.medicare.appointment.dto.*;
import com.medicare.appointment.model.Appointment;
import com.medicare.appointment.model.AppointmentStatus;
import com.medicare.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AuthClient authClient;
    private final DoctorClient doctorClient;
    private final NotificationClient notificationClient;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a");

    public synchronized AppointmentResponse bookAppointment(Long patientId, String patientRole, AppointmentRequest request) {
        if (!"PATIENT".equals(patientRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only patients can book appointments");
        }
        InternalSlotResponse slot = doctorClient.getSlot(request.slotId());
        if (!slot.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Selected slot is not available");
        }

        boolean alreadyBooked = appointmentRepository.existsByAvailabilitySlotIdAndStatusNot(
                request.slotId(), AppointmentStatus.CANCELLED);
        if (alreadyBooked) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This slot has already been booked");
        }

        AuthUserResponse patient = authClient.getUserById(patientId);
        DoctorResponse doctor = doctorClient.getProfile(slot.doctorProfileId());
        Appointment saved = appointmentRepository.save(Appointment.builder()
                .patientId(patientId)
                .patientName(patient.fullName())
                .doctorProfileId(slot.doctorProfileId())
                .doctorName(doctor.doctorName())
                .availabilitySlotId(slot.id())
                .appointmentTime(slot.startTime())
                .notes(request.notes())
                .status(AppointmentStatus.BOOKED)
                .build());
        doctorClient.reserveSlot(slot.id());

        try {
            String formattedTime = slot.startTime().format(DISPLAY_FORMAT);
            String emailBody = """
                    <p>Dear %s,</p>
                    <p>Your appointment has been successfully booked!</p>
                    <div class="info-box">
                        <p><strong>Doctor:</strong> %s</p>
                        <p><strong>Specialization:</strong> %s</p>
                        <p><strong>Date & Time:</strong> %s</p>
                        <p><strong>Hospital:</strong> %s</p>
                    </div>
                    <p>Please arrive 10 minutes before your scheduled time. If you need to cancel, you can do so from your dashboard.</p>
                    <a href="http://localhost:3000" class="btn">Go to Dashboard</a>
                    """.formatted(patient.fullName(), doctor.doctorName(), doctor.specialization(), formattedTime, doctor.hospitalName());

            notificationClient.notify(new NotificationRequest(
                    patient.email(), "EMAIL", "Appointment Confirmed - " + doctor.doctorName(), emailBody));
        } catch (Exception e) {
            log.error("Failed to send booking confirmation email: {}", e.getMessage());
        }

        return toResponse(saved);
    }

    public List<AppointmentResponse> getMyAppointments(Long userId, String role) {
        List<Appointment> appointments = "DOCTOR".equals(role)
                ? appointmentRepository.findByDoctorProfileIdOrderByAppointmentTimeDesc(userId)
                : appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(userId);
        return appointments.stream().map(this::toResponse).toList();
    }

    public List<AppointmentResponse> getDoctorAppointmentsByProfile(Long doctorProfileId) {
        return appointmentRepository.findByDoctorProfileIdOrderByAppointmentTimeDesc(doctorProfileId).stream().map(this::toResponse).toList();
    }

    public void cancel(Long appointmentId, Long userId, String role) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        boolean patientOwns = "PATIENT".equals(role) && appointment.getPatientId().equals(userId);
        boolean doctorOwns = "DOCTOR".equals(role) && appointment.getDoctorProfileId().equals(userId);
        if (!patientOwns && !doctorOwns) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to cancel this appointment");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        doctorClient.releaseSlot(appointment.getAvailabilitySlotId());

        try {
            AuthUserResponse patient = authClient.getUserById(appointment.getPatientId());
            String formattedTime = appointment.getAppointmentTime().format(DISPLAY_FORMAT);
            String cancelledBy = "DOCTOR".equals(role) ? "your doctor" : "you";
            String emailBody = """
                    <p>Dear %s,</p>
                    <p>Your appointment has been cancelled by %s.</p>
                    <div class="info-box">
                        <p><strong>Doctor:</strong> %s</p>
                        <p><strong>Date & Time:</strong> %s</p>
                    </div>
                    <p>If you need to reschedule, please visit your dashboard and book a new appointment.</p>
                    <a href="http://localhost:3000" class="btn">Book New Appointment</a>
                    """.formatted(patient.fullName(), cancelledBy, appointment.getDoctorName(), formattedTime);

            notificationClient.notify(new NotificationRequest(
                    patient.email(), "EMAIL", "Appointment Cancelled - " + appointment.getDoctorName(), emailBody));
        } catch (Exception e) {
            log.error("Failed to send cancellation email: {}", e.getMessage());
        }
    }

    public void complete(Long appointmentId, Long doctorProfileId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        if (!appointment.getDoctorProfileId().equals(doctorProfileId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to complete this appointment");
        }
        if (appointment.getStatus() != AppointmentStatus.BOOKED && appointment.getStatus() != AppointmentStatus.RESCHEDULED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only booked or rescheduled appointments can be completed");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
    }

    public List<Appointment> getAppointmentsForReminder(LocalDateTime start, LocalDateTime end) {
        return appointmentRepository.findByAppointmentTimeBetweenAndStatus(start, end, AppointmentStatus.BOOKED);
    }

    public List<AppointmentResponse> getRecentAppointments() {
        return appointmentRepository.findTop20ByOrderByAppointmentTimeDesc().stream()
                .map(this::toResponse).toList();
    }

    public InternalAppointmentSummary summary() {
        long total = appointmentRepository.count();
        List<Appointment> appointments = appointmentRepository.findAll();
        long booked = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.BOOKED || a.getStatus() == AppointmentStatus.RESCHEDULED).count();
        long cancelled = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count();
        long completed = appointments.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        return new InternalAppointmentSummary(total, booked, cancelled, completed);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getPatientName(),
                appointment.getDoctorProfileId(),
                appointment.getDoctorName(),
                appointment.getAvailabilitySlotId(),
                appointment.getAppointmentTime(),
                appointment.getStatus().name(),
                appointment.getNotes());
    }
}