package com.example.golocal.controller;

import com.example.golocal.entity.Booking;
import com.example.golocal.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Booking> createBooking(
            @RequestParam Long userId,
            @RequestParam Long vehicleId,
            @RequestParam Date startDate,
            @RequestParam Date endDate,
            @RequestParam(required = false) String promoCode) {

        Booking booking = bookingService.createBooking(userId, vehicleId, startDate, endDate, promoCode);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Booking> confirmBooking(@PathVariable Long id, @RequestParam Long userId) {
        Booking booking = bookingService.confirmBooking(id, userId);
        return ResponseEntity.ok(booking);
    }

    @DeleteMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id, @RequestParam Long userId) {
        bookingService.cancelBooking(id, userId);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable Long userId) {
        List<Booking> bookings = bookingService.getUserBookings(userId);
        return ResponseEntity.ok(bookings);
    }
}
