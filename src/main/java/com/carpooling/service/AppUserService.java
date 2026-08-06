package com.carpooling.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.carpooling.config.JwtService;
import com.carpooling.dto.AuthResponse;
import com.carpooling.dto.LoginRequest;
import com.carpooling.dto.RegisterRequest;
import com.carpooling.model.AppUser;
import com.carpooling.model.Role;
import com.carpooling.repository.AppUserRepository;

@Service
@Transactional
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailNotificationService emailNotificationService;

    public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
            EmailNotificationService emailNotificationService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailNotificationService = emailNotificationService;
    }

    public AppUser register(RegisterRequest request) {
        if (request.getEmail() != null && appUserRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (request.getPhone() != null && appUserRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone already exists");
        }

        AppUser user = new AppUser();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(normalizeRole(request.getRole()));
        user.setVehicleModel(request.getVehicleModel());
        user.setLicensePlate(request.getLicensePlate());
        user.setCapacity(request.getCapacity());
        user.setDriverRating(request.getDriverRating());
        user.setContactHistory(request.getContactHistory());
        AppUser saved = appUserRepository.save(user);

        System.out.println("===== USER SAVED =====");
        System.out.println("Saved ID: " + saved.getId());
        System.out.println("Total Users: " + appUserRepository.findAll().size());

        emailNotificationService.sendRegistrationEmail(saved.getEmail(), saved.getName());
        return saved;
    }

    public AuthResponse login(LoginRequest request) {
        AppUser user = appUserRepository.findByEmailIgnoreCaseOrPhone(request.getEmailOrPhone(), request.getEmailOrPhone())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        if (request.getEmailOrPhone() != null && request.getEmailOrPhone().contains("@")) {
            emailNotificationService.sendLoginEmail(user.getEmail(), user.getName());
        }

        String token = jwtService.generateToken(user.getEmail() != null ? user.getEmail() : user.getPhone(),
                Map.of("role", "ROLE_" + user.getRole(), "name", user.getName(), "userId", user.getId()));
        return new AuthResponse(token, user.getId(), user.getName(), user.getRole());
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAll();
    }

    public AppUser findByEmailOrPhone(String identifier) {
        return appUserRepository.findByEmailIgnoreCaseOrPhone(identifier, identifier)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public AppUser save(AppUser user) {
        return appUserRepository.save(user);
    }

    public String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return Role.PASSENGER.name();
        }
        return role.trim().toUpperCase();
    }
}
