package com.example.golocal.service;

import com.example.golocal.entity.Booking;
import com.example.golocal.entity.User;
import com.example.golocal.entity.Vehicle;
import com.example.golocal.repository.BookingRepository;
import com.example.golocal.repository.UserRepository;
import com.example.golocal.repository.VehicleRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PromotionService promotionService;

    public BookingService(BookingRepository bookingRepository,
                          VehicleRepository vehicleRepository,
                          UserRepository userRepository,
                          JavaMailSender mailSender,
                          PromotionService promotionService) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
        this.promotionService = promotionService;
    }

    public Booking createBooking(Long userId, Long vehicleId, Date startDate, Date endDate, String promoCode) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (startDate.after(endDate)) {
            throw new RuntimeException("Start date must be before end date");
        }

        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookings(vehicleId, startDate, endDate);
        if (!overlappingBookings.isEmpty()) {
            throw new RuntimeException("Vehicle is already booked for the selected period");
        }

        Double baseCost = calculateCost(vehicle.getPricePerDay(), startDate, endDate);
        Double totalCost = (promoCode != null && !promoCode.isEmpty())
                ? promotionService.applyDiscount(promoCode, baseCost)
                : baseCost;

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setTotalCost(totalCost);

        Booking savedBooking = bookingRepository.save(booking);
        sendConfirmationEmail(user.getEmail(), savedBooking);
        return savedBooking;
    }

    public Booking confirmBooking(Long id, Long userId) {
        Booking booking = bookingRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Booking not found or unauthorized"));

        if (!booking.getStatus().equals(Booking.BookingStatus.PENDING)) {
            throw new RuntimeException("Booking cannot be confirmed");
        }

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking updatedBooking = bookingRepository.save(booking);
        sendConfirmationEmail(booking.getUser().getEmail(), updatedBooking);
        return updatedBooking;
    }

    public void cancelBooking(Long id, Long userId) {
        Booking booking = bookingRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new RuntimeException("Booking not found or unauthorized"));

        if (booking.getStatus().equals(Booking.BookingStatus.CONFIRMED) ||
                booking.getStatus().equals(Booking.BookingStatus.PENDING)) {
            booking.setStatus(Booking.BookingStatus.CANCELLED);
            bookingRepository.save(booking);
            sendCancellationEmail(booking.getUser().getEmail(), booking);
        } else {
            throw new RuntimeException("Booking cannot be cancelled");
        }
    }
    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    private Double calculateCost(Double pricePerDay, Date startDate, Date endDate) {
        long days = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
        if (days <= 0) {
            throw new RuntimeException("Invalid booking period");
        }
        return pricePerDay * days;
    }
    private void sendConfirmationEmail(String to, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Booking Confirmation - GoLocal");
        message.setText("Dear " + booking.getUser().getEmail() + ",\n\n" +
                "Your booking (ID: " + booking.getId() + ") for vehicle " + booking.getVehicle().getBrand() +
                " has been " + booking.getStatus().toString().toLowerCase() + ".\n" +
                "Details:\n- Start Date: " + booking.getStartDate() + "\n- End Date: " + booking.getEndDate() +
                "\n- Total Cost: $" + booking.getTotalCost() + "\n\nThank you for using GoLocal!");
        mailSender.send(message);
    }

    private void sendCancellationEmail(String to, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Booking Cancellation - GoLocal");
        message.setText("Dear " + booking.getUser().getEmail() + ",\n\n" +
                "Your booking (ID: " + booking.getId() + ") for vehicle " + booking.getVehicle().getBrand() +
                " has been cancelled.\n" +
                "Details:\n- Start Date: " + booking.getStartDate() + "\n- End Date: " + booking.getEndDate() +
                "\n- Total Cost: $" + booking.getTotalCost() + "\n\nThank you for using GoLocal!");
        mailSender.send(message);
    }
}
