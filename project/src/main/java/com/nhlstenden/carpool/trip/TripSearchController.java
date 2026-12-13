
package com.nhlstenden.carpool.trip;

import com.nhlstenden.carpool.CarpoolUser;
import com.nhlstenden.carpool.CarpoolUserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips")
public class TripSearchController
{
    private final TripSearchService tripSearchService;
    private final CarpoolUserService userService;

    public TripSearchController(
            TripSearchService tripSearchService,
            CarpoolUserService userService)
    {
        this.tripSearchService = tripSearchService;
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public TripResponse getTripById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal OidcUser signedInUser)
    {
        CarpoolUser currentUser =
                this.userService.synchronizeUser(signedInUser);

        return this.tripSearchService.getTripById(
                id,
                currentUser.getId()
        );
    }
}
