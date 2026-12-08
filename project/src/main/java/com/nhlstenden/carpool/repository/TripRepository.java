package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository
        extends JpaRepository<Trip, Long> {
}
