package com.carpooling.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.Ride;

public interface RideRepository extends JpaRepository<Ride, Long> {
}
