package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.RouteDistance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RouteDistanceRepository
        extends JpaRepository<RouteDistance, Long> {

    @Query("SELECT r FROM RouteDistance r WHERE r.fromLocation.id = :fromLocationId AND r.toLocation.id = :toLocationId")
    Optional<RouteDistance> findRouteDistance(@Param("fromLocationId") Long fromLocationId, @Param("toLocationId") Long toLocationId);
}
