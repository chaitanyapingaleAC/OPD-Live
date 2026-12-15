package com.opdlive.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.opdlive.entity.AppUser;
import com.opdlive.entity.ClinicService;
import com.opdlive.enums.Role;
import com.opdlive.repository.AppUserRepository;
import com.opdlive.repository.ClinicServiceRepository;

// Runs once at every startup, but only inserts data that is missing
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@opdlive.com";

    private final AppUserRepository appUserRepository;
    private final ClinicServiceRepository clinicServiceRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public DataSeeder(AppUserRepository appUserRepository,
                      ClinicServiceRepository clinicServiceRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.admin.password}") String adminPassword) {
        this.appUserRepository = appUserRepository;
        this.clinicServiceRepository = clinicServiceRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        // 1. Default admin (only if it does not exist)
        if (!appUserRepository.existsByEmail(ADMIN_EMAIL)) {
            AppUser admin = new AppUser("Admin", ADMIN_EMAIL,
                    passwordEncoder.encode(adminPassword), "0000000000", Role.ADMIN);
            appUserRepository.save(admin);
        }

        // 2. Sample services (only if the table is empty)
        if (clinicServiceRepository.count() == 0) {
            clinicServiceRepository.saveAll(List.of(
                    new ClinicService("General Medicine", "General health check-up and treatment", true),
                    new ClinicService("Pediatrics", "Child health care", true),
                    new ClinicService("Orthopedics", "Bone and joint care", true),
                    new ClinicService("Dermatology", "Skin, hair and nail care", true),
                    new ClinicService("Dental Care", "Teeth and oral health", true)));
        }
    }
}
