package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.RouteDistance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteDistanceRepository
        extends JpaRepository<RouteDistance, Long> {
}
