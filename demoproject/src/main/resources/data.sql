-- USERS

INSERT INTO users (id, microsoft_id, name, email) VALUES
    (1, '00000000-0000-4000-8000-000000000001',
    'Daan Driver', 'driver@carpool.test'),

    (2, '00000000-0000-4000-8000-000000000002',
    'Pia Passenger', 'passenger1@carpool.test'),

    (3, '00000000-0000-4000-8000-000000000003',
    'Piet Passenger', 'passenger2@carpool.test'),

    (4, '00000000-0000-4000-8000-000000000004',
    'Nina New', 'newuser@carpool.test');


-- LOCATIONS

INSERT INTO locations (id, name, address) VALUES
    (1, 'Emmen', 'Van Schaikweg 94, 7811 KL Emmen'),
    (2, 'Leeuwarden', 'Rengerslaan 8-10, 8917 DD Leeuwarden'),
    (3, 'Groningen', 'Eemsgolaan 17, 9727 DW Groningen');


-- ROUTE DISTANCES, both ways

INSERT INTO route_distances
(id, from_location_id, to_location_id, distance_in_km)
VALUES
    (1, 1, 2, 115.00),
    (2, 2, 1, 115.00),
    (3, 1, 3, 60.00),
    (4, 3, 1, 60.00),
    (5, 2, 3, 62.00),
    (6, 3, 2, 62.00);


-- EMISSION FACTORS

INSERT INTO emission_factors
(id, fuel_type, co2_grams_per_km)
VALUES
    (1, 'PETROL', 202.0000),
    (2, 'DIESEL', 176.0000),
    (3, 'HYBRID', 145.0000),
    (4, 'ELECTRIC', 78.0000);


-- TRIPS
-- free seats = total seats - accepted bookings.

INSERT INTO trips
(id, driver_id, route_distance_id, emission_factor_id,
 departure_time, total_seats, free_seats, status)
VALUES

    -- Trip 1: Upcoming trip with available seats
    (1, 1, 1, 1,
     TIMESTAMP(CURRENT_DATE + INTERVAL 3 DAY, '08:00:00'),
     3, 2, 'SCHEDULED'),

    -- Trip 2: Full trip
    (2, 1, 2, 2,
     TIMESTAMP(CURRENT_DATE + INTERVAL 4 DAY, '09:00:00'),
     2, 0, 'SCHEDULED'),

    -- Trip 3: Past trip
    (3, 1, 3, 1,
     TIMESTAMP(CURRENT_DATE - INTERVAL 3 DAY, '08:30:00'),
     3, 2, 'SCHEDULED'),

    -- Trip 4: Return journey - outward trip
    (4, 1, 1, 1,
     TIMESTAMP(CURRENT_DATE + INTERVAL 7 DAY, '08:00:00'),
     3, 3, 'SCHEDULED'),

    -- Trip 5: Return journey - return trip
    (5, 1, 2, 1,
     TIMESTAMP(CURRENT_DATE + INTERVAL 7 DAY, '17:00:00'),
     3, 3, 'SCHEDULED'),

    -- Trip 6: Cancelled trip
    (6, 1, 5, 3,
     TIMESTAMP(CURRENT_DATE + INTERVAL 5 DAY, '10:00:00'),
     2, 1, 'CANCELLED'),

    -- Trip 7: Upcoming electric vehicle trip
    (7, 1, 6, 4,
     TIMESTAMP(CURRENT_DATE + INTERVAL 2 DAY, '14:00:00'),
     4, 4, 'SCHEDULED');


-- BOOKINGS
-- only ACCEPTED bookings has a seat

INSERT INTO bookings
(id, passenger_id, trip_id, status,
 requested_at, responded_at)
VALUES

    -- Pia is accepted on trip 1
    (1, 2, 1, 'ACCEPTED',
     CURRENT_TIMESTAMP - INTERVAL 2 DAY,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Pia has a pending request on trip 7
    (2, 2, 7, 'PENDING',
     CURRENT_TIMESTAMP - INTERVAL 2 HOUR,
     NULL),

    -- Pia occupies the first seat on trip 2
    (3, 2, 2, 'ACCEPTED',
     CURRENT_TIMESTAMP - INTERVAL 3 DAY,
     CURRENT_TIMESTAMP - INTERVAL 2 DAY),

    -- Piet occupies the final seat on trip 2
    (4, 3, 2, 'ACCEPTED',
     CURRENT_TIMESTAMP - INTERVAL 2 DAY,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Pia was a passenger on the past trip
    (5, 2, 3, 'ACCEPTED',
     CURRENT_TIMESTAMP - INTERVAL 6 DAY,
     CURRENT_TIMESTAMP - INTERVAL 5 DAY),

    -- Piet's request was rejected
    (6, 3, 4, 'REJECTED',
     CURRENT_TIMESTAMP - INTERVAL 2 DAY,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Piet cancelled his booking
    (7, 3, 5, 'CANCELLED',
     CURRENT_TIMESTAMP - INTERVAL 3 DAY,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Pia was accepted before the trip was cancelled
    (8, 2, 6, 'ACCEPTED',
     CURRENT_TIMESTAMP - INTERVAL 3 DAY,
     CURRENT_TIMESTAMP - INTERVAL 2 DAY);


-- NOTIFICATIONS

INSERT INTO notifications
(id, user_id, trip_id, type, is_read, created_at)
VALUES

    -- Daan receives Pia's pending request
    (1, 1, 7, 'REQUEST_RECEIVED', FALSE,
     CURRENT_TIMESTAMP - INTERVAL 2 HOUR),

    -- Pia's booking was accepted
    (2, 2, 1, 'REQUEST_ACCEPTED', FALSE,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Piet's booking was rejected
    (3, 3, 4, 'REQUEST_REJECTED', TRUE,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Daan receives a booking cancellation
    (4, 1, 5, 'REQUEST_CANCELLED', FALSE,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY),

    -- Pia receives a trip update
    (5, 2, 1, 'TRIP_EDITED', TRUE,
     CURRENT_TIMESTAMP - INTERVAL 12 HOUR),

    -- Pia receives a trip cancellation
    (6, 2, 6, 'TRIP_CANCELLED', FALSE,
     CURRENT_TIMESTAMP - INTERVAL 1 DAY);
