package com.carpooling.controller;

import java.util.List;
import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carpooling.dto.RegisterRequest;
import com.carpooling.model.AppUser;
import com.carpooling.service.AppUserService;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<AppUser> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(appUserService.register(request));
    }

    @GetMapping
    public List<AppUser> allUsers() {
        return appUserService.findAll();
    }

    @GetMapping("/me")
    public ResponseEntity<AppUser> me(Principal principal) {
        return ResponseEntity.ok(appUserService.findByEmailOrPhone(principal.getName()));
    }
}
