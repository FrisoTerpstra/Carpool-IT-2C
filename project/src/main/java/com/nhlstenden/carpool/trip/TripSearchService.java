package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.domain.Booking;
import com.nhlstenden.carpool.domain.BookingStatus;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.repository.BookingRepository;
import com.nhlstenden.carpool.repository.TripRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class TripSearchService
{
    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final TripMapper tripMapper;

    public TripSearchService(
            TripRepository tripRepository,
            BookingRepository bookingRepository,
            TripMapper tripMapper)
    {
        this.tripRepository = tripRepository;
        this.bookingRepository = bookingRepository;
        this.tripMapper = tripMapper;
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long tripId, Long currentUserId)
    {
        Trip trip = this.tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Trip not found"
                ));

        BookingStatus myBookingStatus = this.bookingRepository
                .findFirstByTrip_IdAndPassenger_IdOrderByRequestedAtDescIdDesc(
                        tripId,
                        currentUserId
                )
                .map(Booking::getStatus)
                .orElse(null);

        return this.tripMapper.toResponse(
                trip,
                currentUserId,
                myBookingStatus
        );
    }
}
