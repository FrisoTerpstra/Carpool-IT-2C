package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TripRepository
        extends JpaRepository<Trip, Long>
{
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Trip t
            SET t.freeSeats = t.freeSeats + (:totalSeats - t.totalSeats),
                t.totalSeats = :totalSeats
            WHERE t.id = :tripId
              AND t.totalSeats - t.freeSeats <= :totalSeats
            """)
    int updateSeats(@Param("tripId") Long tripId, @Param("totalSeats") Integer totalSeats);
}
