package com.nhlstenden.carpool.trip;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;

import java.time.LocalDateTime;

public record UpdateTripRequest(
        @Future LocalDateTime departureTime,
        @Min(1) Integer totalSeats)
{
}
