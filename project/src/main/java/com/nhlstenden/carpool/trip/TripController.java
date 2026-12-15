package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.CarpoolUserService;
import com.nhlstenden.carpool.domain.CancellationReason;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TripController
{
    private final CarpoolUserService carpoolUserService;
    private final TripService tripService;

    public TripController(CarpoolUserService carpoolUserService, TripService tripService)
    {
        this.carpoolUserService = carpoolUserService;
        this.tripService = tripService;
    }

    @PostMapping("/trips")
    public ResponseEntity<List<TripResponse>> offerTrip(
            @Valid @RequestBody TripRequest tripRequest,
            @AuthenticationPrincipal OidcUser signedInUser
    )
    {
        CarpoolUser driver = this.carpoolUserService.synchronizeUser(signedInUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(this.tripService.offerTrip(tripRequest, driver));
    }

    @PatchMapping("/trips/{id}")
    public ResponseEntity<TripResponse> updateTrip(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTripRequest updateTripRequest,
            @AuthenticationPrincipal OidcUser signedInUser
            )
    {
        CarpoolUser driver = this.carpoolUserService.synchronizeUser(signedInUser);
        return ResponseEntity.ok().body(this.tripService.updateTrip(id, updateTripRequest.departureTime(),
                updateTripRequest.totalSeats(), driver));
    }

    @PostMapping("/trips/{id}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable Long id,
            @Valid @RequestBody ReasonRequest reasonRequest,
            @AuthenticationPrincipal OidcUser signedInUser
            )
    {
        CarpoolUser driver = this.carpoolUserService.synchronizeUser(signedInUser);
        return ResponseEntity.ok().body(this.tripService.cancelTrip(id, driver, reasonRequest.reason()));
    }
}
