package com.nhlstenden.carpool.domain;

import com.nhlstenden.carpool.CarpoolUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private CarpoolUser driver;

    @ManyToOne(optional = false)
    @JoinColumn(name = "route_distance_id", nullable = false)
    private RouteDistance routeDistance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "emission_factor_id", nullable = false)
    private EmissionFactor emissionFactor;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "total_seats", nullable = false)
    private int totalSeats;

    @Column(name = "free_seats",
            nullable = false,
            updatable = false)
    private int freeSeats;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TripStatus status;

    protected Trip() {
        // Required by JPA
    }

    public Trip(CarpoolUser driver,
                RouteDistance routeDistance,
                EmissionFactor emissionFactor,
                LocalDateTime departureTime,
                int totalSeats) {

        if (totalSeats <= 0) {
            throw new IllegalArgumentException(
                    "Total seats must be greater than zero"
            );
        }

        this.driver = driver;
        this.routeDistance = routeDistance;
        this.emissionFactor = emissionFactor;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.freeSeats = totalSeats;
        this.status = TripStatus.SCHEDULED;
    }

    public Long getId() {
        return id;
    }

    public CarpoolUser getDriver() {
        return driver;
    }

    public RouteDistance getRouteDistance() {
        return routeDistance;
    }

    public EmissionFactor getEmissionFactor() {
        return emissionFactor;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public int getFreeSeats() {
        return freeSeats;
    }

    public TripStatus getStatus() {
        return status;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public void setStatus(TripStatus status) {
        this.status = status;
    }
}
