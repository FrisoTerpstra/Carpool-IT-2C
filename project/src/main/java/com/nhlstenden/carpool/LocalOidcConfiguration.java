package com.nhlstenden.carpool;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

// This client registration is for local Keycloak only. Entra will need its own configuration.
@Configuration
@Profile("dev & !prod")
public class LocalOidcConfiguration
{
    @Bean
    public ClientRegistrationRepository schoolClientRegistration(
            @Value("${carpool.oidc.issuer}") String issuer,
            @Value("${carpool.oidc.backchannel}") String backchannel,
            @Value("${carpool.oidc.client-id}") String clientId,
            @Value("${carpool.oidc.client-secret}") String clientSecret)
    {
        // Browser redirects use localhost. Docker's server-to-server calls use keycloak.
        // Explicit endpoints avoid discovery through a localhost address inside the API container.
        ClientRegistration registration = ClientRegistration.withRegistrationId("school")
                .clientId(clientId)
                .clientSecret(clientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .scope("openid", "profile", "email")
                .issuerUri(issuer)
                .authorizationUri(issuer + "/protocol/openid-connect/auth")
                .tokenUri(backchannel + "/protocol/openid-connect/token")
                .jwkSetUri(backchannel + "/protocol/openid-connect/certs")
                .userInfoUri(backchannel + "/protocol/openid-connect/userinfo")
                .userNameAttributeName("sub")
                .providerConfigurationMetadata(Map.of(
                        "end_session_endpoint", issuer + "/protocol/openid-connect/logout"))
                .clientName("School sign-in (local development)")
                .build();

        return new InMemoryClientRegistrationRepository(registration);
    }
}