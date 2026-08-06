package com.carpooling.controller;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carpooling.dto.AuthResponse;
import com.carpooling.dto.LoginRequest;
import com.carpooling.dto.RegisterRequest;
import com.carpooling.model.AppUser;
import com.carpooling.service.AppUserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<AppUser> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(appUserService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(appUserService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok().build();
    }

    @PostMapping("/me")
    public ResponseEntity<AppUser> me(Principal principal) {
        return ResponseEntity.ok(appUserService.findByEmailOrPhone(principal.getName()));
    }
}
