package com.example.golocal.repository;

import com.example.golocal.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Repository
public interface ReviewRepository extends JpaRepository<Review,Long>
{
    List<Review> findByBookingId(Long bookingId);
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.booking.vehicle.id = :vehicleId")
    Double findAverageRatingByVehicleId(Long vehicleId);
}
