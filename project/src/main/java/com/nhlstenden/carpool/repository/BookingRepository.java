
package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Booking;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookingRepository
        extends JpaRepository<Booking, Long>
{
    Optional<Booking>
    findFirstByTrip_IdAndPassenger_IdOrderByRequestedAtDescIdDesc(
            Long tripId,
            Long passengerId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b
            FROM Booking b
            WHERE b.id = :bookingId
            """)
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );
}
