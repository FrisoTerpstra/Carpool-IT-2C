package com.nhlstenden.carpool.reference;

import com.nhlstenden.carpool.domain.FuelType;

public record EmissionFactorResponse(Long id, FuelType fuelType, double co2GramsPerKm)
{
}
