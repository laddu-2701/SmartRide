package com.carpooling.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import com.carpooling.model.Ride;

@Service
public class FareService {

    private static final BigDecimal BASE_FARE = BigDecimal.valueOf(20);
    private static final BigDecimal RATE_PER_KM = BigDecimal.valueOf(5);

    public BigDecimal estimateFare(Ride ride, int seatsBooked) {
        double distance = ride.getDistanceKm() == null ? 0.0 : ride.getDistanceKm();
        int seatShareCount = ride.getVehicleCapacity() != null && ride.getVehicleCapacity() > 0
                ? ride.getVehicleCapacity()
                : Math.max(seatsBooked, 1);
        BigDecimal distanceValue = BigDecimal.valueOf(distance);
        BigDecimal totalTripFare = BASE_FARE.add(distanceValue.multiply(RATE_PER_KM));
        BigDecimal splitFare = totalTripFare.multiply(BigDecimal.valueOf(Math.max(seatsBooked, 1)))
                .divide(BigDecimal.valueOf(seatShareCount), 2, RoundingMode.HALF_UP);
        return splitFare.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
