package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.domain.*;
import com.nhlstenden.carpool.repository.EmissionFactorRepository;
import com.nhlstenden.carpool.repository.RouteDistanceRepository;
import com.nhlstenden.carpool.repository.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TripService
{
    private final RouteDistanceRepository routeDistanceRepository;
    private final EmissionFactorRepository emissionFactorRepository;
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;

    public TripService(RouteDistanceRepository routeDistanceRepository,
                       EmissionFactorRepository emissionFactorRepository,
                       TripRepository tripRepository,
                       TripMapper tripMapper)
    {
        this.routeDistanceRepository = routeDistanceRepository;
        this.emissionFactorRepository = emissionFactorRepository;
        this.tripRepository = tripRepository;
        this.tripMapper = tripMapper;
    }

    @Transactional
    public List<TripResponse> offerTrip(TripRequest tripRequest, CarpoolUser driver)
    {
        List<Trip> trips = new ArrayList<>();

        if ((tripRequest.returnTime() == null) != (tripRequest.returnSeats() == null))
        {
            throw badRequest("Both or neither return trip fields must be filled");
        }

        RouteDistance departureRouteDistance = this.routeDistanceRepository.findRouteDistance(tripRequest.fromLocationId(), tripRequest.toLocationId())
                .orElseThrow(() -> badRequest("No route found"));

        EmissionFactor emissionFactor = this.emissionFactorRepository.findById(tripRequest.emissionFactorId())
                .orElseThrow(() -> badRequest("No emission factor found"));

        trips.add(new Trip(driver, departureRouteDistance, emissionFactor, tripRequest.departureTime(), tripRequest.totalSeats()));

        if (tripRequest.returnTime() != null)
        {
            if (!tripRequest.returnTime().isAfter(tripRequest.departureTime()))
            {
                throw badRequest("Return time must be set later than departure time");
            }

            RouteDistance returnRouteDistance = this.routeDistanceRepository.findRouteDistance(tripRequest.toLocationId(), tripRequest.fromLocationId())
                    .orElseThrow(() -> badRequest("No route found"));

            trips.add(new Trip(driver, returnRouteDistance, emissionFactor, tripRequest.returnTime(), tripRequest.returnSeats()));
        }

        this.tripRepository.saveAll(trips);

        return convertTrips(trips, driver);
    }

    @Transactional
    public TripResponse updateTrip(Long tripId, LocalDateTime departureTime, Integer totalSeats, CarpoolUser currentUser)
    {
        Trip trip = this.tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No trip found"));

        if (!trip.getDriver().getId().equals(currentUser.getId()))
        {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the driver can edit this trip");
        }

        if (trip.getStatus() == TripStatus.CANCELLED)
        {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cancelled trip cannot be edited");
        }

        if (departureTime != null)
        {
            trip.setDepartureTime(departureTime);
        }

        if (totalSeats != null)
        {
            int changedRows = this.tripRepository.updateSeats(tripId, totalSeats);

            if (changedRows == 0)
            {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "More seats are taken than the new total");
            }

            trip = this.tripRepository.findById(tripId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No trip found"));
        }

        return this.tripMapper.toResponse(trip, trip.getDriver().getId(), null);
    }

    @Transactional
    public TripResponse cancelTrip(Long tripId, CarpoolUser currentUser, CancellationReason reason)
    {
        Trip trip = this.tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No trip found"));

        if (!trip.getDriver().getId().equals(currentUser.getId()))
        {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the driver can cancel this trip");
        }

        trip.setStatus(TripStatus.CANCELLED);

        return this.tripMapper.toResponse(trip, trip.getDriver().getId(), null);
    }

    private ResponseStatusException badRequest(String message)
    {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private List<TripResponse> convertTrips(List<Trip> trips, CarpoolUser driver)
    {
        List<TripResponse> tripResponses = new ArrayList<>();

        for (Trip trip : trips)
        {
            tripResponses.add(this.tripMapper.toResponse(
                    trip,
                    driver.getId(),
                    null));
        }

        return tripResponses;
    }
}
