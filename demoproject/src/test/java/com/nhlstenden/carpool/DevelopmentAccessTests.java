package com.nhlstenden.carpool;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class DevelopmentAccessTests extends DatabaseIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Value("${carpool.oidc.issuer}")
    private String issuer;

    private OidcUser user(String subject, String name, String email)
    {
        OidcIdToken token = new OidcIdToken("test-token", Instant.now(),
                Instant.now().plusSeconds(300),
                Map.of("sub", subject, "iss", this.issuer, "name", name, "email", email));
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_USER")), token);
    }

    @Test
    void testApi_withoutSession_returnsUnauthorized() throws Exception
    {
        this.mockMvc.perform(get("/api/me")).andExpect(result ->
        {
            assertEquals(401, result.getResponse().getStatus());
            assertNull(result.getResponse().getHeader("Location"));
            if (result.getRequest().getSession(false) != null)
            {
                assertNull(result.getRequest().getSession(false).getAttribute("SPRING_SECURITY_SAVED_REQUEST"));
            }
        });
    }

    @Test
    void testHome_withoutSession_redirectsToSchoolLogin() throws Exception
    {
        MvcResult result = this.mockMvc.perform(get("/")).andReturn();
        assertEquals(302, result.getResponse().getStatus());
        assertTrue(result.getResponse().getHeader("Location").endsWith("/oauth2/authorization/school"));
    }

    @Test
    void testSchoolLogin_usesLocalKeycloak() throws Exception
    {
        MvcResult result = this.mockMvc.perform(get("/oauth2/authorization/school")).andReturn();
        assertEquals(302, result.getResponse().getStatus());
        assertTrue(result.getResponse().getHeader("Location").startsWith(
                this.issuer + "/protocol/openid-connect/auth"));
        String redirect = java.net.URLDecoder.decode(result.getResponse().getHeader("Location"),
                java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(redirect.contains("/login/oauth2/code/school"));
    }

    @Test
    void testCurrentUser_authenticatedSession_usesIdentityRatherThanBrowserUserId() throws Exception
    {
        OidcUser signedInUser = this.user("session-user", "Session User", "session@example.test");
        MvcResult result = this.mockMvc.perform(get("/api/me").param("userId", "99999")
                .with(oidcLogin().oidcUser(signedInUser))).andReturn();

        assertEquals(200, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentAsString().contains("session@example.test"));
        assertFalse(result.getResponse().getContentAsString().contains("microsoftId"));
    }

    @Test
    void testCsrf_readCookieAndSendHeader_allowsLogoutButRejectsMissingOrWrongTokens() throws Exception
    {
        MvcResult bootstrap = this.mockMvc.perform(get("/api/csrf")).andReturn();
        Cookie tokenCookie = bootstrap.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(tokenCookie);
        assertFalse(tokenCookie.isHttpOnly());

        this.mockMvc.perform(post("/logout")).andExpect(result ->
        {
            assertEquals(403, result.getResponse().getStatus());
        });
        this.mockMvc.perform(post("/logout").cookie(tokenCookie)
                .header("X-XSRF-TOKEN", "wrong")).andExpect(result ->
        {
            assertEquals(403, result.getResponse().getStatus());
        });
        this.mockMvc.perform(post("/logout").cookie(tokenCookie)
                .header("X-XSRF-TOKEN", tokenCookie.getValue())).andExpect(result ->
        {
            assertEquals(302, result.getResponse().getStatus());
        });
    }

    @Test
    void testLogout_maskedFormToken_allowsBrowserNavigation() throws Exception
    {
        MvcResult bootstrap = this.mockMvc.perform(get("/api/csrf")).andReturn();
        tools.jackson.databind.json.JsonMapper mapper = new tools.jackson.databind.json.JsonMapper();
        String formToken = mapper.readTree(bootstrap.getResponse().getContentAsString()).get("token").asText();

        MvcResult logout = this.mockMvc.perform(post("/logout")
                .cookie(bootstrap.getResponse().getCookie("XSRF-TOKEN"))
                .param("_csrf", formToken)).andReturn();

        assertEquals(302, logout.getResponse().getStatus());
    }

    @Test
    void testDevelopmentSecurity_prodAlsoActive_doesNotEnableLocalConfiguration()
    {
        ApplicationContextRunner runner = new ApplicationContextRunner();
        runner = runner.withUserConfiguration(DevelopmentSecurityConfiguration.class, LocalOidcConfiguration.class);
        runner = runner.withInitializer(context ->
        {
            context.getEnvironment().setActiveProfiles("dev", "prod");
        });
        runner.run(context ->
        {
            assertTrue(context.getBeansOfType(SecurityFilterChain.class).isEmpty());
        });
    }
}
