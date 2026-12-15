package com.nhlstenden.carpool;

import com.nhlstenden.carpool.domain.Notification;
import com.nhlstenden.carpool.domain.NotificationType;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.repository.CarpoolUserRepository;
import com.nhlstenden.carpool.repository.NotificationRepository;
import com.nhlstenden.carpool.repository.TripRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class NotificationServiceTests extends DatabaseIntegrationTest
{
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private CarpoolUserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testCreateNotification_savesRecipientTripTypeAndUnreadStatus()
    {
        // Use the shared test data: user 2 is Sam, and trip 1 already exists.
        CarpoolUser recipient = this.userRepository.findById(2L).orElseThrow();
        Trip trip = this.tripRepository.findById(1L).orElseThrow();
        long countBefore = this.notificationRepository.count();

        Notification createdNotification = this.notificationService.createNotification(
                recipient, trip, NotificationType.REQUEST_ACCEPTED);

        assertNotNull(createdNotification.getId());
        Long notificationId = createdNotification.getId();

        // Flush the SQL and clear JPA's stored objects, so the assertions check a database read.
        this.entityManager.flush();
        this.entityManager.clear();
        Notification savedNotification = this.notificationRepository.findById(notificationId).orElseThrow();

        assertEquals(countBefore + 1, this.notificationRepository.count());
        assertEquals(2L, savedNotification.getUser().getId());
        assertEquals(1L, savedNotification.getTrip().getId());
        assertEquals(NotificationType.REQUEST_ACCEPTED, savedNotification.getType());
        assertFalse(savedNotification.isRead());
        assertNotNull(savedNotification.getCreatedAt());
    }
}
