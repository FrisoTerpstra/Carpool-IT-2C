package com.nhlstenden.carpool.tripoffer;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.domain.EmissionFactor;
import com.nhlstenden.carpool.domain.RouteDistance;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.repository.EmissionFactorRepository;
import com.nhlstenden.carpool.repository.RouteDistanceRepository;
import com.nhlstenden.carpool.repository.TripRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class TripService
{
    private final RouteDistanceRepository routeDistanceRepository;
    private final EmissionFactorRepository emissionFactorRepository;
    private final TripRepository tripRepository;

    public TripService(RouteDistanceRepository routeDistanceRepository, EmissionFactorRepository emissionFactorRepository, TripRepository tripRepository)
    {
        this.routeDistanceRepository = routeDistanceRepository;
        this.emissionFactorRepository = emissionFactorRepository;
        this.tripRepository = tripRepository;
    }

    @Transactional
    public List<Trip> offerTrip(TripRequest tripRequest, CarpoolUser driver)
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

        return this.tripRepository.saveAll(trips);
    }

    private ResponseStatusException badRequest(String message)
    {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
