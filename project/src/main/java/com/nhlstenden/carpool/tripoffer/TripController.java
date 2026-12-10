package com.nhlstenden.carpool.tripoffer;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.CarpoolUserService;
import com.nhlstenden.carpool.domain.Trip;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    public ResponseEntity<List<Trip>> offerTrip(
            @Valid @RequestBody TripRequest tripRequest,
            @AuthenticationPrincipal OidcUser signedInUser
    )
    {
        CarpoolUser driver = this.carpoolUserService.synchronizeUser(signedInUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(this.tripService.offerTrip(tripRequest, driver));
    }
}
