package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository
        extends JpaRepository<Location, Long> {
}
