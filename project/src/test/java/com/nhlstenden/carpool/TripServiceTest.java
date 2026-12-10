package com.nhlstenden.carpool;

import static org.junit.jupiter.api.Assertions.*;

import com.nhlstenden.carpool.trip.TripRequest;
import com.nhlstenden.carpool.trip.TripService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

public class TripServiceTest extends DatabaseIntegrationTest
{

    @Autowired
    private TripService tripService;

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
}
