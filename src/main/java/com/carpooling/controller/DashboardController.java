package com.carpooling.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carpooling.service.AppUserService;
import com.carpooling.service.BookingService;
import com.carpooling.service.RideService;
import java.security.Principal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import com.carpooling.model.AppUser;
import com.carpooling.model.Booking;
import com.carpooling.model.Notification;
import com.carpooling.model.PaymentRecord;
import com.carpooling.model.Ride;
import com.carpooling.service.NotificationService;
import com.carpooling.service.PaymentService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final AppUserService appUserService;
    private final RideService rideService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    public DashboardController(AppUserService appUserService, RideService rideService, BookingService bookingService,
            PaymentService paymentService, NotificationService notificationService) {
        this.appUserService = appUserService;
        this.rideService = rideService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
    }

    @GetMapping
    public Map<String, Object> dashboard() {
        System.out.println("===== DASHBOARD =====");
        System.out.println("Dashboard Users: " + appUserService.findAll().size());

        Map<String, Object> response = new HashMap<>();
        response.put("users", appUserService.findAll().size());
        response.put("rides", rideService.findAll().size());
        response.put("bookings", bookingService.findAll().size());
        return response;
    }

    @GetMapping("/driver")
    public Map<String, Object> driverDashboard(Principal principal) {
        AppUser driver = appUserService.findByEmailOrPhone(principal.getName());
        List<Ride> rides = rideService.findAll().stream()
                .filter(ride -> driver.getName().equalsIgnoreCase(ride.getDriverName()))
                .sorted(Comparator.comparing(Ride::getRideDate).reversed())
                .collect(Collectors.toList());
        List<Booking> bookings = bookingService.findAll().stream()
                .filter(booking -> rides.stream().anyMatch(ride -> ride.getId().equals(booking.getRideId())))
                .collect(Collectors.toList());
        List<Notification> notifications = notificationService.findAll().stream()
                .filter(notification -> driver.getName().equalsIgnoreCase(notification.getRecipientName()))
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("profile", driver);
        response.put("rides", rides);
        response.put("bookings", bookings);
        response.put("notifications", notifications);
        return response;
    }

    @GetMapping("/passenger")
    public Map<String, Object> passengerDashboard(Principal principal) {
        AppUser passenger = appUserService.findByEmailOrPhone(principal.getName());
        List<Booking> bookings = bookingService.findAll().stream()
                .filter(booking -> passenger.getName().equalsIgnoreCase(booking.getPassengerName()))
                .collect(Collectors.toList());
        List<PaymentRecord> payments = paymentService.findAll().stream()
                .filter(payment -> bookings.stream().anyMatch(booking -> booking.getId().equals(payment.getBookingId())))
                .collect(Collectors.toList());
        List<Notification> notifications = notificationService.findAll().stream()
                .filter(notification -> passenger.getName().equalsIgnoreCase(notification.getRecipientName()))
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("profile", passenger);
        response.put("bookings", bookings);
        response.put("payments", payments);
        response.put("notifications", notifications);
        return response;
    }
}
