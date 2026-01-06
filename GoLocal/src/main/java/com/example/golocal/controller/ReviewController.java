package com.example.golocal.controller;

import com.example.golocal.entity.Review;
import com.example.golocal.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/{bookingId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Review> createReview(
            @PathVariable Long bookingId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String comment) {
        Review review = reviewService.createReview(bookingId, rating, comment);
        return ResponseEntity.ok(review);
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Review>> getReviewsByBookingId(@PathVariable Long bookingId) {
        List<Review> reviews = reviewService.getReviewsByBookingId(bookingId);
        return ResponseEntity.ok(reviews);
    }

    @GetMapping("/vehicles/{vehicleId}/average")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Double> getAverageRatingByVehicleId(@PathVariable Long vehicleId) {
        Double averageRating = reviewService.getAverageRatingByVehicleId(vehicleId);
        return ResponseEntity.ok(averageRating);
    }
}