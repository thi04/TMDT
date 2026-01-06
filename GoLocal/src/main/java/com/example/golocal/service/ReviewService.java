package com.example.golocal.service;

import com.example.golocal.entity.Booking;
import com.example.golocal.entity.Review;
import com.example.golocal.repository.BookingRepository;
import com.example.golocal.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ReviewService {
    private  final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    public ReviewService(ReviewRepository reviewRepository, BookingRepository bookingRepository)
    {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
    }
    public Review createReview(Long bookingId, Integer rating, String comment) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        if (!booking.getStatus().equals(Booking.BookingStatus.COMPLETED)) {
            throw new RuntimeException("Can only review completed bookings");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setRating(rating);
        review.setComment(comment);
        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByBookingId(Long bookingId) {
        return reviewRepository.findByBookingId(bookingId);
    }

    public Double getAverageRatingByVehicleId(Long vehicleId) {
        Double average = reviewRepository.findAverageRatingByVehicleId(vehicleId);
        return average != null ? average : 0.0;
    }}
