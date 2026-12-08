package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {
}
