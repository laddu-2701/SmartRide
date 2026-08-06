package com.carpooling.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpooling.model.Review;
import com.carpooling.repository.ReviewRepository;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final NotificationService notificationService;

    public ReviewService(ReviewRepository reviewRepository, NotificationService notificationService) {
        this.reviewRepository = reviewRepository;
        this.notificationService = notificationService;
    }

    public Review save(Review review) {
        review.setCreatedAt(LocalDateTime.now());
        Review saved = reviewRepository.save(review);
        notificationService.create(review.getReviewerName(), "REVIEW", "Thanks for reviewing ride #" + review.getRideId());
        return saved;
    }

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }
}
