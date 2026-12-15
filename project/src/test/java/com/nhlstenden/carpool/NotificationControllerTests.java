package com.nhlstenden.carpool;

import com.nhlstenden.carpool.domain.Notification;
import com.nhlstenden.carpool.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

// Roll back changes after each test, so marking a notification as read cannot affect another test.
@Transactional
class NotificationControllerTests extends DatabaseIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Value("${carpool.oidc.issuer}")
    private String issuer;

    // Reuse Sam's simulated login. His subject matches user 2 in data.sql.
    private RequestPostProcessor loginAsSam()
    {
        return oidcLogin().idToken(token ->
        {
            token.claim("iss", this.issuer);
            token.claim("sub", "00000000-0000-4000-8000-000000000002");
            token.claim("name", "Sam Passenger");
            token.claim("email", "sam@example.test");
        });
    }

    private Cookie csrfCookie() throws Exception
    {
        // Follow api.js: fetch the cookie, then send its value in the X-XSRF-TOKEN header.
        MvcResult result = this.mockMvc.perform(get("/api/csrf")).andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(cookie);
        return cookie;
    }

    @Test
    void testGetNotifications_withoutLogin_returns401() throws Exception
    {
        int status = this.mockMvc.perform(get("/api/notifications"))
                .andReturn()
                .getResponse()
                .getStatus();

        assertEquals(401, status);
    }

    @Test
    void testGetNotifications_loggedIn_returns200() throws Exception
    {
        int status = this.mockMvc.perform(get("/api/notifications").with(this.loginAsSam()))
                .andReturn()
                .getResponse()
                .getStatus();

        assertEquals(200, status);
    }

    @Test
    void testGetNotifications_loggedIn_returnsOnlyOwnNotifications() throws Exception
    {
        MvcResult result = this.mockMvc.perform(get("/api/notifications")
                .with(this.loginAsSam())).andReturn();

        assertEquals(200, result.getResponse().getStatus());

        JsonNode notifications = new JsonMapper().readTree(result.getResponse().getContentAsString());
        List<Long> returnedIds = new ArrayList<>();
        for (JsonNode notification : notifications)
        {
            returnedIds.add(notification.get("id").asLong());
            // The response contains a trip ID, not complete user or trip objects.
            assertFalse(notification.has("user"));
            assertFalse(notification.has("trip"));
        }

        // data.sql gives Sam notifications 2, 5 and 6. Alex and Lee own the other records.
        assertEquals(3, returnedIds.size());
        assertEquals(Set.of(2L, 5L, 6L), Set.copyOf(returnedIds));
    }

    @Test
    void testGetNotifications_loggedIn_returnsNewestFirst() throws Exception
    {
        // Give Sam's records distinct, fixed times. This avoids relying on timing or tied timestamps.
        this.jdbcTemplate.update("UPDATE notifications SET created_at = ? WHERE id = ?",
                LocalDateTime.of(2026, 1, 1, 10, 0), 2L);
        this.jdbcTemplate.update("UPDATE notifications SET created_at = ? WHERE id = ?",
                LocalDateTime.of(2026, 1, 1, 9, 0), 5L);
        this.jdbcTemplate.update("UPDATE notifications SET created_at = ? WHERE id = ?",
                LocalDateTime.of(2026, 1, 1, 11, 0), 6L);

        MvcResult result = this.mockMvc.perform(get("/api/notifications")
                .with(this.loginAsSam())).andReturn();

        assertEquals(200, result.getResponse().getStatus());
        JsonNode notifications = new JsonMapper().readTree(result.getResponse().getContentAsString());

        assertEquals(3, notifications.size());
        assertEquals(6L, notifications.get(0).get("id").asLong());
        assertEquals(2L, notifications.get(1).get("id").asLong());
        assertEquals(5L, notifications.get(2).get("id").asLong());
    }

    @Test
    void testMarkAsRead_ownNotification_returns204AndSavesChange() throws Exception
    {
        // Notification 2 belongs to Sam and starts unread in data.sql.
        assertFalse(this.notificationRepository.findById(2L).orElseThrow().isRead());
        Cookie tokenCookie = this.csrfCookie();

        MvcResult result = this.mockMvc.perform(post("/api/notifications/2/read")
                .with(this.loginAsSam()).cookie(tokenCookie)
                .header("X-XSRF-TOKEN", tokenCookie.getValue())).andReturn();

        assertEquals(204, result.getResponse().getStatus());
        assertEquals("", result.getResponse().getContentAsString());

        // Read a fresh entity from MariaDB rather than checking only the object already in memory.
        this.entityManager.flush();
        this.entityManager.clear();
        Notification savedNotification = this.notificationRepository.findById(2L).orElseThrow();
        assertTrue(savedNotification.isRead());
    }

    @Test
    void testMarkAsRead_anotherUsersNotification_returns404AndLeavesItUnread() throws Exception
    {
        // Notification 1 belongs to Alex. Sam must not be able to change it.
        assertFalse(this.notificationRepository.findById(1L).orElseThrow().isRead());
        Cookie tokenCookie = this.csrfCookie();

        MvcResult result = this.mockMvc.perform(post("/api/notifications/1/read")
                .with(this.loginAsSam()).cookie(tokenCookie)
                .header("X-XSRF-TOKEN", tokenCookie.getValue())).andReturn();

        assertEquals(404, result.getResponse().getStatus());

        this.entityManager.flush();
        this.entityManager.clear();
        assertFalse(this.notificationRepository.findById(1L).orElseThrow().isRead());
    }

    @Test
    void testMarkAsRead_withoutCsrf_returns403AndLeavesItUnread() throws Exception
    {
        // A signed-in user still needs a CSRF token for a POST request.
        MvcResult result = this.mockMvc.perform(post("/api/notifications/2/read")
                .with(this.loginAsSam())).andReturn();

        assertEquals(403, result.getResponse().getStatus());
        assertFalse(this.notificationRepository.findById(2L).orElseThrow().isRead());
    }

}
