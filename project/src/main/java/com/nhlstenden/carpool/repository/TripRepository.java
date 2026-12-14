
package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Trip;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TripRepository extends JpaRepository<Trip, Long>
{
    @Modifying
    @Query(
            value = """
                UPDATE trips
                SET free_seats = free_seats - 1
                WHERE id = :tripId
                  AND free_seats > 0
                  AND status = 'SCHEDULED'
                  AND departure_time > CURRENT_TIMESTAMP
                """,
            nativeQuery = true
    )
    int takeSeatIfAvailable(@Param("tripId") Long tripId);
}
