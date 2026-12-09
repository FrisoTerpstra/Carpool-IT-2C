package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.domain.BookingStatus;
import com.nhlstenden.carpool.domain.FuelType;
import com.nhlstenden.carpool.domain.TripStatus;

import java.time.LocalDateTime;

public record TripResponse(
        Long id,
        LocationResponse from,
        LocationResponse to,
        LocalDateTime departureTime,
        int totalSeats,
        int freeSeats,
        FuelType fuelType,
        TripStatus status,
        String driverName,
        boolean ownTrip,
        BookingStatus myBookingStatus
)
{
}
