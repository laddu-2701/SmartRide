package com.carpooling.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carpooling.model.Booking;
import com.carpooling.model.PaymentRecord;
import com.carpooling.repository.BookingRepository;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RideService rideService;
    private final FareService fareService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository, RideService rideService,
            FareService fareService, PaymentService paymentService, NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.rideService = rideService;
        this.fareService = fareService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
    }

    public Booking bookRide(Booking booking) {
        var ride = rideService.getRide(booking.getRideId());
        if (booking.getSeatsBooked() <= 0) {
            throw new IllegalArgumentException("Seats booked must be at least 1");
        }
        if (ride.getAvailableSeats() < booking.getSeatsBooked()) {
            throw new IllegalArgumentException("Not enough seats available");
        }

        ride.setAvailableSeats(ride.getAvailableSeats() - booking.getSeatsBooked());
        rideService.save(ride);

    BigDecimal fare = fareService.estimateFare(ride, booking.getSeatsBooked());
    booking.setFareAmount(fare);
    booking.setPaymentStatus("PROCESSING");
        booking.setBookedAt(LocalDateTime.now());

    Booking savedBooking = bookingRepository.save(booking);
    PaymentRecord paymentRecord = paymentService.recordPayment(savedBooking, fare);
    savedBooking.setPaymentReference(paymentRecord.getPaymentReference());
    savedBooking.setPaymentStatus(paymentRecord.getPaymentStatus());
    Booking confirmedBooking = bookingRepository.save(savedBooking);

    notificationService.create(booking.getPassengerName(), "BOOKING",
        "Your booking for ride #" + booking.getRideId() + " is confirmed.");
    notificationService.create(ride.getDriverName(), "BOOKING",
        "A passenger booked ride #" + booking.getRideId() + ".");

    return confirmedBooking;
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }
}
