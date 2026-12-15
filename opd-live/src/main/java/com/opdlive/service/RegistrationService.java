package com.opdlive.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.opdlive.dto.RegisterRequest;
import com.opdlive.entity.AppUser;
import com.opdlive.enums.Role;
import com.opdlive.repository.AppUserRepository;

@Service
public class RegistrationService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registers a new patient. Throws IllegalArgumentException if the email already exists.
    public void registerPatient(RegisterRequest request) {
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("This email is already registered");
        }

        AppUser user = new AppUser(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),   // BCrypt
                request.getMobile(),
                Role.USER);                                      // every new user is a patient

        appUserRepository.save(user);
    }
}
