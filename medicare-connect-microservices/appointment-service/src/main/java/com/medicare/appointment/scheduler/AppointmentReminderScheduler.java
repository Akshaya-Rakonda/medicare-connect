package com.medicare.appointment.scheduler;

import com.medicare.appointment.client.AuthClient;
import com.medicare.appointment.client.NotificationClient;
import com.medicare.appointment.dto.AuthUserResponse;
import com.medicare.appointment.dto.NotificationRequest;
import com.medicare.appointment.model.Appointment;
import com.medicare.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentReminderScheduler {

    private final AppointmentService appointmentService;
    private final AuthClient authClient;
    private final NotificationClient notificationClient;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a");

    // Runs every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * *")
    public void sendAppointmentReminders() {
        log.info("Running appointment reminder scheduler...");

        LocalDateTime tomorrowStart = LocalDate.now().plusDays(1).atStartOfDay();
        LocalDateTime tomorrowEnd = tomorrowStart.plusDays(1);

        List<Appointment> upcomingAppointments = appointmentService.getAppointmentsForReminder(tomorrowStart, tomorrowEnd);

        log.info("Found {} appointments for tomorrow", upcomingAppointments.size());

        for (Appointment appointment : upcomingAppointments) {
            try {
                AuthUserResponse patient = authClient.getUserById(appointment.getPatientId());
                String formattedTime = appointment.getAppointmentTime().format(DISPLAY_FORMAT);

                String emailBody = """
                        <p>Dear %s,</p>
                        <p>This is a friendly reminder that you have an appointment scheduled for <strong>tomorrow</strong>.</p>
                        <div class="info-box">
                            <p><strong>Doctor:</strong> %s</p>
                            <p><strong>Date & Time:</strong> %s</p>
                        </div>
                        <p>Please make sure to arrive 10 minutes before your scheduled time. If you need to cancel, please do so from your dashboard as soon as possible.</p>
                        <p>We look forward to seeing you!</p>
                        <a href="http://localhost:3000" class="btn">Go to Dashboard</a>
                        """.formatted(patient.fullName(), appointment.getDoctorName(), formattedTime);

                notificationClient.notify(new NotificationRequest(
                        patient.email(), "EMAIL", "Appointment Reminder - Tomorrow with " + appointment.getDoctorName(), emailBody));

                log.info("Reminder sent to {} for appointment {}", patient.email(), appointment.getId());
            } catch (Exception e) {
                log.error("Failed to send reminder for appointment {}: {}", appointment.getId(), e.getMessage());
            }
        }
    }
}