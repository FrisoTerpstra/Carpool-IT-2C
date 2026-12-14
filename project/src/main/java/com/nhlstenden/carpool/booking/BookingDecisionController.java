
package com.nhlstenden.carpool.booking;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.CarpoolUserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingDecisionController
{
    private final BookingService bookingService;
    private final CarpoolUserService userService;

    public BookingDecisionController(
            BookingService bookingService,
            CarpoolUserService userService)
    {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @PostMapping("/{id}/accept")
    public TripBookingResponse acceptBooking(
            @PathVariable("id") Long bookingId,
            @AuthenticationPrincipal OidcUser signedInUser)
    {
        CarpoolUser driver =
                this.userService.synchronizeUser(signedInUser);

        return this.bookingService.acceptBooking(
                bookingId,
                driver
        );
    }
}
