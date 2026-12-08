package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.EmissionFactor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmissionFactorRepository
        extends JpaRepository<EmissionFactor, Long> {
}
