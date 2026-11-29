package com.nhlstenden.carpool;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

// Development uses real OpenID Connect against local Keycloak, rather than open access.
@Configuration
@Profile("dev & !prod")
public class DevelopmentSecurityConfiguration
{
    @Bean
    public SecurityFilterChain developmentSecurity(HttpSecurity http,
            SchoolOidcUserService schoolUsers, ClientRegistrationRepository registrations) throws Exception
    {
        PathPatternRequestMatcher apiRequests = PathPatternRequestMatcher.withDefaults().matcher("/api/**");

        http.authorizeHttpRequests(requests ->
        {
            requests.requestMatchers("/error", "/js/**", "/api/csrf",
                    "/oauth2/**", "/login/**").permitAll();
            requests.anyRequest().authenticated();
        });

        http.oauth2Login(login ->
        {
            login.loginPage("/oauth2/authorization/school");
            login.userInfoEndpoint(userInfo ->
            {
                userInfo.oidcUserService(schoolUsers);
            });
        });

        http.exceptionHandling(exceptions ->
        {
            // Fetch calls receive 401 instead of HTML or a redirect to Keycloak.
            exceptions.defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    apiRequests);
            exceptions.defaultAuthenticationEntryPointFor(
                    new LoginUrlAuthenticationEntryPoint("/oauth2/authorization/school"),
                    AnyRequestMatcher.INSTANCE);
        });

        // A failed fetch must not become the page shown after the user signs in.
        HttpSessionRequestCache savedPages = new HttpSessionRequestCache();
        savedPages.setRequestMatcher(new NegatedRequestMatcher(apiRequests));
        http.requestCache(cache -> cache.requestCache(savedPages));

        http.csrf(csrf ->
        {
            // Spring 7's JavaScript support uses readable XSRF-TOKEN cookies and
            // X-XSRF-TOKEN headers, and refreshes tokens after login/logout.
            csrf.spa();
        });

        OidcClientInitiatedLogoutSuccessHandler logoutHandler =
                new OidcClientInitiatedLogoutSuccessHandler(registrations);
        logoutHandler.setPostLogoutRedirectUri("{baseUrl}/");
        http.logout(logout ->
        {
            logout.logoutSuccessHandler(logoutHandler);
            logout.deleteCookies("CARPOOL_SESSION");
        });

        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
