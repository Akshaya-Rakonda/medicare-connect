package com.medicare.doctor.config;

import com.medicare.doctor.model.AvailabilitySlot;
import com.medicare.doctor.model.DoctorProfile;
import com.medicare.doctor.repository.AvailabilitySlotRepository;
import com.medicare.doctor.repository.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    @Bean
    CommandLineRunner seed(DoctorProfileRepository doctorProfileRepository, AvailabilitySlotRepository availabilitySlotRepository) {
        return args -> {
            LocalDate today = LocalDate.now();
            int created = 0;

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    2L, "Cardiologist", "Cardiology", 15,
                    "MBBS, MD (Cardiology), FACC",
                    "Dr. Sarah Johnson is a board-certified cardiologist with over 15 years of experience in diagnosing and treating heart conditions. She specializes in preventive cardiology, heart failure management, and cardiac imaging.",
                    new BigDecimal("150.00"), "Medicare Heart & Vascular Center",
                    9, 11, 14);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    3L, "Dermatologist", "Dermatology", 10,
                    "MBBS, MD (Dermatology)",
                    "Dr. Michael Chen is a skilled dermatologist specializing in medical and cosmetic dermatology. He treats conditions including acne, eczema, psoriasis, and skin cancer screening.",
                    new BigDecimal("120.00"), "Medicare Skin & Wellness Clinic",
                    10, 13, 16);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    4L, "Orthopedic Surgeon", "Orthopedics", 12,
                    "MBBS, MS (Orthopedics), Fellowship in Sports Medicine",
                    "Dr. Emily Davis is an orthopedic surgeon specializing in sports injuries, joint replacements, and fracture management. She has performed over 2000 successful surgeries.",
                    new BigDecimal("180.00"), "Medicare Orthopedic & Sports Hospital",
                    8, 11, 15);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    5L, "Neurologist", "Neurology", 18,
                    "MBBS, DM (Neurology), PhD",
                    "Dr. James Wilson is a senior neurologist with 18 years of experience treating neurological disorders including epilepsy, stroke, migraines, and Parkinson's disease.",
                    new BigDecimal("200.00"), "Medicare Neurosciences Institute",
                    10, 14, 16);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    6L, "Pediatrician", "Pediatrics", 8,
                    "MBBS, MD (Pediatrics)",
                    "Dr. Priya Patel is a compassionate pediatrician dedicated to providing comprehensive healthcare for children from newborns to adolescents. She focuses on preventive care and developmental assessments.",
                    new BigDecimal("100.00"), "Medicare Children's Hospital",
                    9, 12, 15);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    7L, "Gynecologist", "Obstetrics & Gynecology", 14,
                    "MBBS, MS (OB-GYN), Fellowship in Reproductive Medicine",
                    "Dr. Lisa Anderson is an experienced gynecologist and obstetrician specializing in women's health, prenatal care, and reproductive medicine.",
                    new BigDecimal("160.00"), "Medicare Women's Health Center",
                    10, 13, 16);

            created += seedDoctor(doctorProfileRepository, availabilitySlotRepository, today,
                    8L, "General Physician", "General Medicine", 20,
                    "MBBS, MD (Internal Medicine)",
                    "Dr. Robert Martinez is a seasoned general physician with 20 years of practice. He specializes in preventive medicine, chronic disease management, and comprehensive health checkups.",
                    new BigDecimal("80.00"), "Medicare Family Health Clinic",
                    8, 11, 14);

            if (created > 0) {
                log.info("Seeded {} new doctor profiles with availability slots", created);
            } else {
                log.info("All sample doctor profiles already exist. No new profiles seeded.");
            }
        };
    }

    private int seedDoctor(DoctorProfileRepository profileRepo, AvailabilitySlotRepository slotRepo,
                           LocalDate today, Long userId, String specialization, String department,
                           int experienceYears, String qualification, String bio,
                           BigDecimal consultationFee, String hospitalName,
                           int hour1, int hour2, int hour3) {
        if (profileRepo.findByUserId(userId).isPresent()) {
            return 0;
        }

        DoctorProfile profile = profileRepo.save(DoctorProfile.builder()
                .userId(userId)
                .specialization(specialization)
                .department(department)
                .experienceYears(experienceYears)
                .qualification(qualification)
                .bio(bio)
                .consultationFee(consultationFee)
                .hospitalName(hospitalName)
                .build());

        // Slot 1: Tomorrow
        slotRepo.save(AvailabilitySlot.builder()
                .doctorProfileId(profile.getId())
                .startTime(today.plusDays(1).atTime(hour1, 0))
                .endTime(today.plusDays(1).atTime(hour1 + 1, 0))
                .available(true).build());

        // Slot 2: Day after tomorrow
        slotRepo.save(AvailabilitySlot.builder()
                .doctorProfileId(profile.getId())
                .startTime(today.plusDays(2).atTime(hour2, 0))
                .endTime(today.plusDays(2).atTime(hour2 + 1, 0))
                .available(true).build());

        // Slot 3: 3 days from now
        slotRepo.save(AvailabilitySlot.builder()
                .doctorProfileId(profile.getId())
                .startTime(today.plusDays(3).atTime(hour3, 0))
                .endTime(today.plusDays(3).atTime(hour3 + 1, 0))
                .available(true).build());

        log.info("Seeded doctor profile: {} - {} with 3 slots", specialization, hospitalName);
        return 1;
    }
}