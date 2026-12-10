package com.nhlstenden.carpool.tripoffer;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TripRequest(@NotNull Long fromLocationId,
                          @NotNull Long toLocationId,
                          @Future @NotNull LocalDateTime departureTime,
                          @NotNull @Min(1) Integer totalSeats,
                          @NotNull Long emissionFactorId,
                          @Future LocalDateTime returnTime,
                          @Min(1) Integer returnSeats)
{
}
