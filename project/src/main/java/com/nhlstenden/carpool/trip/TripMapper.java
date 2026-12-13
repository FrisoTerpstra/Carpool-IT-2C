package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.domain.BookingStatus;
import com.nhlstenden.carpool.domain.Location;
import com.nhlstenden.carpool.domain.RouteDistance;
import com.nhlstenden.carpool.domain.Trip;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class TripMapper
{
    public TripResponse toResponse(
            Trip trip,
            Long currentUserId,
            BookingStatus myBookingStatus)
    {
        RouteDistance routeDistance = trip.getRouteDistance();

        boolean ownTrip = Objects.equals(
                trip.getDriver().getId(),
                currentUserId
        );

        return new TripResponse(
                trip.getId(),
                this.mapLocation(routeDistance.getFromLocation()),
                this.mapLocation(routeDistance.getToLocation()),
                trip.getDepartureTime(),
                trip.getTotalSeats(),
                trip.getFreeSeats(),
                trip.getEmissionFactor().getFuelType(),
                trip.getStatus(),
                trip.getDriver().getName(),
                ownTrip,
                myBookingStatus
        );
    }

    private LocationResponse mapLocation(Location location)
    {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getAddress()
        );
    }
}
