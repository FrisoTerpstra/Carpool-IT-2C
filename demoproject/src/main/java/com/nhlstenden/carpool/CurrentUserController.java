package com.nhlstenden.carpool;

import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CurrentUserController
{
    private final CarpoolUserService userService;

    public CurrentUserController(CarpoolUserService userService)
    {
        this.userService = userService;
    }

    @GetMapping("/api/me")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal OidcUser signedInUser)
    {
        // Identity comes from the verified session, never a userId supplied by JavaScript.
        CarpoolUser user = this.userService.synchronizeUser(signedInUser);
        return new CurrentUserResponse(user);
    }

    @GetMapping("/api/csrf")
    public Map<String, String> csrf(CsrfToken token)
    {
        // Forms need Spring's masked token; Fetch headers use the plain cookie value.
        // Accessing the deferred token also ensures the readable cookie is sent.
        return Map.of("token", token.getToken(), "parameterName", token.getParameterName());
    }
}
