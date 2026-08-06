package com.carpooling.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.carpooling.model.Booking;
import com.carpooling.model.AppUser;
import com.carpooling.service.AppUserService;
import com.carpooling.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AppUserService appUserService;

    public BookingController(BookingService bookingService, AppUserService appUserService) {
        this.bookingService = bookingService;
        this.appUserService = appUserService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Booking> bookRide(@RequestBody Booking booking, Principal principal) {
        AppUser passenger = appUserService.findByEmailOrPhone(principal.getName());
        if (booking.getPassengerName() == null || booking.getPassengerName().isBlank()) {
            booking.setPassengerName(passenger.getName());
        }
        return ResponseEntity.ok(bookingService.bookRide(booking));
    }

    @GetMapping
    public List<Booking> allBookings() {
        return bookingService.findAll();
    }
}
