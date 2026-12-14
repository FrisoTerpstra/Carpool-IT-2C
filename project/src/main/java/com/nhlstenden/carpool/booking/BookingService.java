package com.nhlstenden.carpool.booking;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.domain.Booking;
import com.nhlstenden.carpool.domain.BookingStatus;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.domain.TripStatus;
import com.nhlstenden.carpool.repository.BookingRepository;
import com.nhlstenden.carpool.repository.TripRepository;
import com.nhlstenden.carpool.trip.TripMapper;
import com.nhlstenden.carpool.trip.TripResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
public class BookingService
{
    private final BookingRepository bookingRepository;
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;

    public BookingService(
            BookingRepository bookingRepository,
            TripRepository tripRepository,
            TripMapper tripMapper)
    {
        this.bookingRepository = bookingRepository;
        this.tripRepository = tripRepository;
        this.tripMapper = tripMapper;
    }

    @Transactional
    public MyBookingResponse requestToJoin(
            Long tripId,
            CarpoolUser passenger)
    {
        Trip trip = this.tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Trip not found"
                ));

        if (Objects.equals(
                trip.getDriver().getId(),
                passenger.getId()))
        {
            throw this.conflict(
                    "OWN_TRIP",
                    "You cannot book your own trip"
            );
        }

        if (trip.getStatus() != TripStatus.SCHEDULED
                || !trip.getDepartureTime().isAfter(LocalDateTime.now()))
        {
            throw this.conflict(
                    "TRIP_NOT_AVAILABLE",
                    "The trip is no longer available"
            );
        }

        if (trip.getFreeSeats() <= 0)
        {
            throw this.conflict(
                    "TRIP_FULL",
                    "The trip is full"
            );
        }

        Optional<Booking> previousBooking =
                this.bookingRepository
                        .findFirstByTrip_IdAndPassenger_IdOrderByRequestedAtDescIdDesc(
                                tripId,
                                passenger.getId()
                        );

        if (previousBooking.isPresent()
                && previousBooking.get().getStatus()
                != BookingStatus.CANCELLED)
        {
            throw this.conflict(
                    "BOOKING_ALREADY_EXISTS",
                    "You already have a booking for this trip"
            );
        }

        Booking booking = new Booking(passenger, trip);

        booking = this.bookingRepository.saveAndFlush(booking);

        TripResponse tripResponse = this.tripMapper.toResponse(
                trip,
                passenger.getId(),
                booking.getStatus()
        );

        return new MyBookingResponse(
                booking.getId(),
                booking.getStatus(),
                booking.getRequestedAt(),
                booking.getRespondedAt(),
                tripResponse
        );
    }

    @Transactional
    public TripBookingResponse acceptBooking(
            Long bookingId,
            CarpoolUser driver)
    {
        Booking booking = this.bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        Trip trip = booking.getTrip();

        // Only the trip driver can accept requests.
        if (!Objects.equals(
                trip.getDriver().getId(),
                driver.getId()))
        {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the trip driver can accept bookings"
            );
        }

        // Only pending requests can be accepted.
        if (booking.getStatus() != BookingStatus.PENDING)
        {
            throw this.conflict(
                    "BOOKING_NOT_PENDING",
                    "The booking is not pending"
            );
        }

        // The trip must still be available.
        if (trip.getStatus() != TripStatus.SCHEDULED
                || !trip.getDepartureTime()
                .isAfter(LocalDateTime.now()))
        {
            throw this.conflict(
                    "TRIP_NOT_AVAILABLE",
                    "The trip is no longer available"
            );
        }

        // Atomically reserve one available seat.
        int updatedRows = this.tripRepository
                .takeSeatIfAvailable(trip.getId());

        if (updatedRows == 0)
        {
            throw this.conflict(
                    "TRIP_FULL",
                    "No free seats are available"
            );
        }

        booking.setStatus(BookingStatus.ACCEPTED);
        booking.setRespondedAt(LocalDateTime.now());

        this.bookingRepository.saveAndFlush(booking);

        return new TripBookingResponse(
                booking.getId(),
                booking.getPassenger().getName(),
                booking.getStatus(),
                booking.getRequestedAt(),
                booking.getRespondedAt()
        );
    }

    private ResponseStatusException conflict(
            String code,
            String message)
    {
        ResponseStatusException exception =
                new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        message
                );

        exception.getBody().setProperty("code", code);

        return exception;
    }
}
