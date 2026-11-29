package com.nhlstenden.carpool;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import static org.junit.jupiter.api.Assertions.*;

class CarpoolUserServiceTests extends DatabaseIntegrationTest
{
    @Autowired
    private CarpoolUserService userService;

    @Autowired
    private CarpoolUserRepository userRepository;

    @Value("${carpool.oidc.issuer}")
    private String issuer;

    private OidcUser identity(String issuer, String subject, String name, String email)
    {
        OidcIdToken token = new OidcIdToken("test-token", Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("iss", issuer, "sub", subject, "name", name, "email", email));
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_USER")), token);
    }

    @Test
    void testSynchronize_sameSubject_updatesNameAndEmailWithoutCreatingAnotherUser()
    {
        CarpoolUser first = this.userService.synchronizeUser(
                this.identity(this.issuer, "profile-update-user", "First Name", "first@example.test"));
        CarpoolUser updated = this.userService.synchronizeUser(
                this.identity(this.issuer, "profile-update-user", "Changed Name", "changed@example.test"));

        assertEquals(first.getId(), updated.getId());
        assertEquals("Changed Name", updated.getName());
        assertEquals("changed@example.test", updated.getEmail());
    }

    @Test
    void testSynchronize_twoSubjectsWithSameEmail_createsSeparateUsers()
    {
        CarpoolUser first = this.userService.synchronizeUser(
                this.identity(this.issuer, "subject-one", "First User", "shared@example.test"));
        CarpoolUser second = this.userService.synchronizeUser(
                this.identity(this.issuer, "subject-two", "Second User", "shared@example.test"));

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void testSynchronize_unknownIssuerOrMissingEmail_rejectsIdentity()
    {
        assertThrows(OAuth2AuthenticationException.class, () ->
        {
            this.userService.synchronizeUser(
                    this.identity("https://other.example.test", "foreign-user", "Foreign User", "user@example.test"));
        });
        assertThrows(OAuth2AuthenticationException.class, () ->
        {
            this.userService.synchronizeUser(
                    this.identity(this.issuer, "missing-email-user", "Missing Email", ""));
        });
        assertTrue(this.userRepository.findByMicrosoftId("foreign-user").isEmpty());
        assertTrue(this.userRepository.findByMicrosoftId("missing-email-user").isEmpty());
    }
}