package com.carpooling.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByRideId(Long rideId);
    List<Booking> findByPassengerNameIgnoreCase(String passengerName);
}
