package com.carpooling.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carpooling.model.RideTrackingEvent;
import com.carpooling.service.RideTrackingService;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final RideTrackingService rideTrackingService;

    public TrackingController(RideTrackingService rideTrackingService) {
        this.rideTrackingService = rideTrackingService;
    }

    @PostMapping("/{rideId}")
    public ResponseEntity<RideTrackingEvent> addUpdate(@PathVariable Long rideId, @RequestBody RideTrackingEvent event) {
        return ResponseEntity.ok(rideTrackingService.addUpdate(rideId, event));
    }

    @GetMapping("/{rideId}")
    public List<RideTrackingEvent> history(@PathVariable Long rideId) {
        return rideTrackingService.findByRideId(rideId);
    }
}
