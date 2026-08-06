package com.carpooling.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.carpooling.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
}
