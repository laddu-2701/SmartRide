package com.carpooling.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carpooling.service.AppUserService;
import com.carpooling.service.BookingService;
import com.carpooling.service.NotificationService;
import com.carpooling.service.PaymentService;
import com.carpooling.service.ReviewService;
import com.carpooling.service.RideService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppUserService appUserService;
    private final RideService rideService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final ReviewService reviewService;
    private final NotificationService notificationService;

    public AdminController(AppUserService appUserService, RideService rideService, BookingService bookingService,
            PaymentService paymentService, ReviewService reviewService, NotificationService notificationService) {
        this.appUserService = appUserService;
        this.rideService = rideService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.reviewService = reviewService;
        this.notificationService = notificationService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        System.out.println("===== ADMIN SUMMARY =====");
        System.out.println("Admin Users: " + appUserService.findAll().size());

        Map<String, Object> response = new HashMap<>();
        response.put("users", appUserService.findAll().size());
        response.put("rides", rideService.findAll().size());
        response.put("bookings", bookingService.findAll().size());
        response.put("payments", paymentService.findAll().size());
        response.put("reviews", reviewService.findAll().size());
        response.put("notifications", notificationService.findAll().size());
        BigDecimal revenue = paymentService.findAll().stream()
                .map(record -> record.getAmount() == null ? BigDecimal.ZERO : record.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        response.put("revenue", revenue);
        return response;
    }
}
