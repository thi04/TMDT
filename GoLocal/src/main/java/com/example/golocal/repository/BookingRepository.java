package com.example.golocal.repository;

import com.example.golocal.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("SELECT b FROM Booking b WHERE b.vehicle.id = :vehicleId AND " +
            "((b.startDate <= :endDate AND b.endDate >= :startDate) AND b.status NOT IN ('CANCELLED', 'COMPLETED'))")
    List<Booking> findOverlappingBookings(Long vehicleId, java.sql.Date startDate, java.sql.Date endDate);

    List<Booking> findByUserId(Long userId);

    Optional<Booking> findByIdAndUserId(Long id, Long userId);
}