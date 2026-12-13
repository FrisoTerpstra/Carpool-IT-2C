
package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository
        extends JpaRepository<Booking, Long>
{
    Optional<Booking>
    findFirstByTrip_IdAndPassenger_IdOrderByRequestedAtDescIdDesc(
            Long tripId,
            Long passengerId
    );
}
