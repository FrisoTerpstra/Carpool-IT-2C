package com.nhlstenden.carpool;

import static org.junit.jupiter.api.Assertions.*;

import com.nhlstenden.carpool.domain.CancellationReason;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.domain.TripStatus;
import com.nhlstenden.carpool.repository.TripRepository;
import com.nhlstenden.carpool.trip.TripRequest;
import com.nhlstenden.carpool.trip.TripService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

public class TripServiceTest extends DatabaseIntegrationTest
{

    @Autowired
    private TripService tripService;

    @Autowired
    private CarpoolUserRepository carpoolUserRepository;

    @Autowired
    private TripRepository tripRepository;

    @Test
    public void offerTrip_invalidReturnInfo_throwsBadRequest()
    {
        TripRequest tripRequest = new TripRequest(
                1L,
                2L,
                LocalDateTime.now().plusDays(1),
                4,
                1L,
                LocalDateTime.now().plusDays(2),
                null);

        CarpoolUser driver = new CarpoolUser("67", "JakubM", "email@example.com");

        assertThrows(ResponseStatusException.class, () -> this.tripService.offerTrip(tripRequest, driver));
    }

    @Test
    public void updateTrip_notTheDriver_throwsForbidden()
    {
        CarpoolUser notDriver = new CarpoolUser("111", "Friso", "email@emaxplee.com");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> this.tripService
                .updateTrip(1L, null, 5, notDriver));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    @Transactional
    public void cancelTrip_validCancellation_setCancelledTripStatus()
    {
        CarpoolUser alex = this.carpoolUserRepository.findByMicrosoftId("00000000-0000-4000-8000-000000000001")
                .orElseThrow();

        Trip trip = this.tripRepository.findById(1L)
                .orElseThrow();

        this.tripService.cancelTrip(1L, alex, CancellationReason.SICK);

        assertEquals(TripStatus.CANCELLED, trip.getStatus());
    }
}
