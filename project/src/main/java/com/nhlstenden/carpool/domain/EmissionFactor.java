package com.nhlstenden.carpool.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "emission_factors")
public class EmissionFactor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false,
            unique = true, length = 20)
    private FuelType fuelType;

    @Column(name = "co2_grams_per_km", nullable = false)
    private double co2GramsPerKm;

    protected EmissionFactor() {
        // Required by JPA
    }

    public EmissionFactor(FuelType fuelType,
                          double co2GramsPerKm) {
        this.fuelType = fuelType;
        this.co2GramsPerKm = co2GramsPerKm;
    }

    public Long getId() {
        return id;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public double getCo2GramsPerKm() {
        return co2GramsPerKm;
    }
}
