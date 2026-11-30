package com.nhlstenden.carpool;

import com.nhlstenden.carpool.repository.BookingRepository;
import com.nhlstenden.carpool.repository.EmissionFactorRepository;
import com.nhlstenden.carpool.repository.LocationRepository;
import com.nhlstenden.carpool.repository.NotificationRepository;
import com.nhlstenden.carpool.repository.RouteDistanceRepository;
import com.nhlstenden.carpool.repository.TripRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class RepositorySmokeTest extends DatabaseIntegrationTest {

    @Autowired
    private CarpoolUserRepository userRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private EmissionFactorRepository emissionFactorRepository;

    @Autowired
    private RouteDistanceRepository routeDistanceRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void testAllRepositoriesCanReadFromDatabase() {

        assertNotNull(userRepository.findAll());

        assertNotNull(locationRepository.findAll());

        assertNotNull(emissionFactorRepository.findAll());

        assertNotNull(routeDistanceRepository.findAll());

        assertNotNull(tripRepository.findAll());

        assertNotNull(bookingRepository.findAll());

        assertNotNull(notificationRepository.findAll());
    }
}
