
package com.nhlstenden.carpool.booking;

import com.nhlstenden.carpool.domain.BookingStatus;

import java.time.LocalDateTime;

public record TripBookingResponse(
        Long id,
        String passengerName,
        BookingStatus status,
        LocalDateTime requestedAt,
        LocalDateTime respondedAt
)
{
}
