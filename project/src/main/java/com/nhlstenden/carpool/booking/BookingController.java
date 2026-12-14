package com.nhlstenden.carpool.booking;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.CarpoolUserService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips")
public class BookingController
{
    private final BookingService bookingService;
    private final CarpoolUserService userService;

    public BookingController(
            BookingService bookingService,
            CarpoolUserService userService)
    {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @PostMapping("/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public MyBookingResponse requestToJoin(
            @PathVariable("id") Long tripId,
            @AuthenticationPrincipal OidcUser signedInUser)
    {
        CarpoolUser passenger =
                this.userService.synchronizeUser(signedInUser);

        return this.bookingService.requestToJoin(
                tripId,
                passenger
        );
    }
}
