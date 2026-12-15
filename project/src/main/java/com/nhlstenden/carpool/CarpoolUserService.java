package com.nhlstenden.carpool;

import java.util.Optional;

import com.nhlstenden.carpool.repository.CarpoolUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarpoolUserService
{
    private final CarpoolUserRepository userRepository;
    private final String allowedIssuer;

    public CarpoolUserService(CarpoolUserRepository userRepository,
            @Value("${carpool.oidc.issuer:}") String allowedIssuer)
    {
        this.userRepository = userRepository;
        this.allowedIssuer = allowedIssuer;
    }

    @Transactional
    public CarpoolUser getCurrentUser()
    {
        // Spring keeps the authenticated identity for the current request here.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof OidcUser))
        {
            throw new AuthenticationCredentialsNotFoundException("Sign in with your school account first");
        }

        OidcUser signedInUser = (OidcUser) authentication.getPrincipal();
        // Reuse the issuer check and database lookup; never take a user ID from the browser.
        return this.synchronizeUser(signedInUser);
    }

    @Transactional
    public CarpoolUser synchronizeUser(OidcUser signedInUser)
    {
        // A subject identifies a user within one issuer. This database supports
        // one configured issuer; do not mix Keycloak and Entra accounts in it.
        if (signedInUser.getIssuer() == null
                || !signedInUser.getIssuer().toString().equals(this.allowedIssuer))
        {
            throw this.invalidIdentity("Unexpected identity provider");
        }

        String subject = signedInUser.getSubject();
        String name = signedInUser.getFullName();
        String email = signedInUser.getEmail();

        if (subject == null || subject.isBlank() || subject.length() > 255
                || name == null || name.isBlank() || name.length() > 150
                || email == null || email.isBlank() || email.length() > 255)
        {
            throw this.invalidIdentity("The school account must provide a subject, name and email");
        }

        Optional<CarpoolUser> existingUser = this.userRepository.findByMicrosoftId(subject);
        CarpoolUser user;
        if (existingUser.isPresent())
        {
            user = existingUser.get();
            user.updateProfile(name, email);
        }
        else
        {
            user = new CarpoolUser(subject, name, email);
        }

        return this.userRepository.saveAndFlush(user);
    }

    private OAuth2AuthenticationException invalidIdentity(String message)
    {
        return new OAuth2AuthenticationException(new OAuth2Error("invalid_school_identity"), message);
    }
}