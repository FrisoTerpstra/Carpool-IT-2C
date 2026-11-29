package com.nhlstenden.carpool;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class SchoolOidcUserService extends OidcUserService
{
    private final CarpoolUserService userService;

    public SchoolOidcUserService(CarpoolUserService userService)
    {
        this.userService = userService;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request)
    {
        // Spring validates the ID token before loading this identity.
        OidcUser signedInUser = super.loadUser(request);
        this.userService.synchronizeUser(signedInUser);
        return signedInUser;
    }
}