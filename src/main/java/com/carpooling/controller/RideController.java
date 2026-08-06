package com.carpooling.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.carpooling.model.AppUser;
import com.carpooling.model.Ride;
import com.carpooling.model.RideTrackingEvent;
import com.carpooling.service.AppUserService;
import com.carpooling.service.RideService;
import com.carpooling.service.RideTrackingService;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService rideService;
    private final RideTrackingService rideTrackingService;
    private final AppUserService appUserService;

    public RideController(RideService rideService, RideTrackingService rideTrackingService, AppUserService appUserService) {
        this.rideService = rideService;
        this.rideTrackingService = rideTrackingService;
        this.appUserService = appUserService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<Ride> createRide(@RequestBody Ride ride, Principal principal) {
        AppUser driver = appUserService.findByEmailOrPhone(principal.getName());
        ride.setDriverName(driver.getName());
        ride.setVehicleModel(driver.getVehicleModel());
        ride.setLicensePlate(driver.getLicensePlate());
        ride.setVehicleCapacity(driver.getCapacity());
        ride.setDriverRating(driver.getDriverRating());
        if (ride.getAvailableSeats() <= 0 && driver.getCapacity() != null) {
            ride.setAvailableSeats(driver.getCapacity());
        }
        return ResponseEntity.ok(rideService.createRide(ride));
    }

    @GetMapping
    public List<Ride> allRides() {
        return rideService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRide(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.getRide(id));
    }

    @GetMapping("/match")
    public List<Ride> matchRides(@RequestParam(required = false) String source,
            @RequestParam(required = false) String destination) {
        return rideService.matchRides(source, destination);
    }

    @GetMapping("/search")
    public List<Ride> searchRides(@RequestParam(required = false) String source,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String vehicleModel,
            @RequestParam(required = false) Double minDriverRating) {
        return rideService.searchRides(source, destination, date, minPrice, maxPrice, vehicleModel, minDriverRating);
    }

    @GetMapping("/{id}/fare")
    public Map<String, Object> estimateFare(@PathVariable Long id,
            @RequestParam(defaultValue = "1") int seats) {
        BigDecimal fare = rideService.estimateFare(id, seats);
        return Map.of("rideId", id, "seats", seats, "estimatedFare", fare);
    }

    @PostMapping("/{id}/track")
    public ResponseEntity<RideTrackingEvent> trackRide(@PathVariable Long id, @RequestBody RideTrackingEvent event) {
        return ResponseEntity.ok(rideTrackingService.addUpdate(id, event));
    }

    @GetMapping("/{id}/tracking")
    public List<RideTrackingEvent> trackingHistory(@PathVariable Long id) {
        return rideTrackingService.findByRideId(id);
    }
}
