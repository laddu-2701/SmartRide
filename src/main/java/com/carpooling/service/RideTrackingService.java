package com.carpooling.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpooling.model.Ride;
import com.carpooling.model.RideTrackingEvent;
import com.carpooling.repository.RideTrackingRepository;

@Service
@Transactional
public class RideTrackingService {

    private final RideTrackingRepository rideTrackingRepository;
    private final RideService rideService;

    public RideTrackingService(RideTrackingRepository rideTrackingRepository, RideService rideService) {
        this.rideTrackingRepository = rideTrackingRepository;
        this.rideService = rideService;
    }

    public RideTrackingEvent addUpdate(Long rideId, RideTrackingEvent event) {
        Ride ride = rideService.getRide(rideId);
        ride.setCurrentLocation(event.getCurrentLocation());
        ride.setRouteStatus(event.getStatus());
        rideService.save(ride);

        event.setRideId(rideId);
        event.setUpdatedAt(LocalDateTime.now());
        return rideTrackingRepository.save(event);
    }

    public List<RideTrackingEvent> findByRideId(Long rideId) {
        return rideTrackingRepository.findByRideIdOrderByUpdatedAtDesc(rideId);
    }
}
