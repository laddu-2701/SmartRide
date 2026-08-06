package com.carpooling.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpooling.model.Ride;
import com.carpooling.repository.RideRepository;

@Service
@Transactional
public class RideService {

    private final RideRepository rideRepository;
    private final NotificationService notificationService;
    private final FareService fareService;

    public RideService(RideRepository rideRepository, NotificationService notificationService, FareService fareService) {
        this.rideRepository = rideRepository;
        this.notificationService = notificationService;
        this.fareService = fareService;
    }

    public Ride createRide(Ride ride) {
        if (ride.getCurrentLocation() == null || ride.getCurrentLocation().isBlank()) {
            ride.setCurrentLocation(ride.getSourceCity());
        }
        if (ride.getRouteStatus() == null || ride.getRouteStatus().isBlank()) {
            ride.setRouteStatus("SCHEDULED");
        }
        Ride savedRide = rideRepository.save(ride);
        notificationService.create(savedRide.getDriverName(), "RIDE",
                "Your ride from " + savedRide.getSourceCity() + " to " + savedRide.getDestinationCity() + " is live.");
        return savedRide;
    }

    public List<Ride> findAll() {
        return rideRepository.findAll();
    }

    public Ride getRide(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ride not found: " + id));
    }

    public Ride save(Ride ride) {
        return rideRepository.save(ride);
    }

    public List<Ride> matchRides(String source, String destination) {
        String sourceValue = source == null ? "" : source.trim().toLowerCase(Locale.ROOT);
        String destinationValue = destination == null ? "" : destination.trim().toLowerCase(Locale.ROOT);
        return rideRepository.findAll().stream()
                .filter(ride -> sourceValue.isBlank() || ride.getSourceCity().toLowerCase(Locale.ROOT).contains(sourceValue))
                .filter(ride -> destinationValue.isBlank() || ride.getDestinationCity().toLowerCase(Locale.ROOT).contains(destinationValue))
                .collect(Collectors.toList());
    }

    public List<Ride> searchRides(String source, String destination, String rideDate,
            java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, String vehicleModel, Double minDriverRating) {
        String sourceValue = source == null ? "" : source.trim().toLowerCase(Locale.ROOT);
        String destinationValue = destination == null ? "" : destination.trim().toLowerCase(Locale.ROOT);
        String vehicleValue = vehicleModel == null ? "" : vehicleModel.trim().toLowerCase(Locale.ROOT);

        return rideRepository.findAll().stream()
                .filter(ride -> sourceValue.isBlank() || ride.getSourceCity().toLowerCase(Locale.ROOT).contains(sourceValue))
                .filter(ride -> destinationValue.isBlank() || ride.getDestinationCity().toLowerCase(Locale.ROOT).contains(destinationValue))
                .filter(ride -> rideDate == null || rideDate.isBlank() || ride.getRideDate().toString().equals(rideDate))
                .filter(ride -> minPrice == null || ride.getPrice().compareTo(minPrice) >= 0)
                .filter(ride -> maxPrice == null || ride.getPrice().compareTo(maxPrice) <= 0)
                .filter(ride -> vehicleValue.isBlank() || Optional.ofNullable(ride.getVehicleModel()).orElse("").toLowerCase(Locale.ROOT).contains(vehicleValue))
                .filter(ride -> minDriverRating == null || (ride.getDriverRating() != null && ride.getDriverRating() >= minDriverRating))
                .collect(Collectors.toList());
    }

    public java.math.BigDecimal estimateFare(Long rideId, int seatsBooked) {
        Ride ride = getRide(rideId);
        return fareService.estimateFare(ride, seatsBooked);
    }

    public Ride updateTracking(Long rideId, String location, String status) {
        Ride ride = getRide(rideId);
        ride.setCurrentLocation(location);
        ride.setRouteStatus(status);
        return rideRepository.save(ride);
    }
}
