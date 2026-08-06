package com.carpooling.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.RideTrackingEvent;

public interface RideTrackingRepository extends JpaRepository<RideTrackingEvent, Long> {
    List<RideTrackingEvent> findByRideIdOrderByUpdatedAtDesc(Long rideId);
}
