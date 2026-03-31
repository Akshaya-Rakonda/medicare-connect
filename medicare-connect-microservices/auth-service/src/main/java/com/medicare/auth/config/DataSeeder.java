package com.medicare.auth.config;

import com.medicare.auth.model.Role;
import com.medicare.auth.model.User;
import com.medicare.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository) {
        return args -> {
            String encodedPassword = passwordEncoder.encode("Password@123");
            int created = 0;

            // Admin
            created += seedUser(userRepository, "Admin User", "admin@medicare.com", encodedPassword, "9000000000", Role.ADMIN);

            // Doctors
            created += seedUser(userRepository, "Dr. Sarah Johnson", "sarah.johnson@medicare.com", encodedPassword, "9001000001", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. Michael Chen", "michael.chen@medicare.com", encodedPassword, "9001000002", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. Emily Davis", "emily.davis@medicare.com", encodedPassword, "9001000003", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. James Wilson", "james.wilson@medicare.com", encodedPassword, "9001000004", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. Priya Patel", "priya.patel@medicare.com", encodedPassword, "9001000005", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. Lisa Anderson", "lisa.anderson@medicare.com", encodedPassword, "9001000006", Role.DOCTOR);
            created += seedUser(userRepository, "Dr. Robert Martinez", "robert.martinez@medicare.com", encodedPassword, "9001000007", Role.DOCTOR);

            // Patients
            created += seedUser(userRepository, "John Smith", "john.smith@gmail.com", encodedPassword, "9002000001", Role.PATIENT);
            created += seedUser(userRepository, "Emma Williams", "emma.williams@gmail.com", encodedPassword, "9002000002", Role.PATIENT);
            created += seedUser(userRepository, "David Brown", "david.brown@gmail.com", encodedPassword, "9002000003", Role.PATIENT);
            created += seedUser(userRepository, "Sophia Garcia", "sophia.garcia@gmail.com", encodedPassword, "9002000004", Role.PATIENT);

            if (created > 0) {
                log.info("Seeded {} new users. All sample passwords: Password@123", created);
            } else {
                log.info("All sample users already exist. No new users seeded.");
            }
        };
    }

    private int seedUser(UserRepository repo, String fullName, String email, String encodedPassword, String phone, Role role) {
        if (repo.findByEmail(email).isPresent()) {
            return 0;
        }
        repo.save(User.builder()
                .fullName(fullName)
                .email(email)
                .password(encodedPassword)
                .phoneNumber(phone)
                .role(role)
                .enabled(true)
                .build());
        log.info("Seeded user: {} ({})", fullName, role);
        return 1;
    }
}