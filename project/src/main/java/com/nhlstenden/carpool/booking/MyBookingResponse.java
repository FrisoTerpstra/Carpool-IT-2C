package com.nhlstenden.carpool.booking;

import com.nhlstenden.carpool.domain.BookingStatus;
import com.nhlstenden.carpool.trip.TripResponse;

import java.time.LocalDateTime;

public record MyBookingResponse(
        Long id,
        BookingStatus status,
        LocalDateTime requestedAt,
        LocalDateTime respondedAt,
        TripResponse trip
)
{
}
