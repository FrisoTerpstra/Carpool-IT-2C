package com.nhlstenden.carpool.reference;

import com.nhlstenden.carpool.domain.EmissionFactor;
import com.nhlstenden.carpool.domain.Location;
import com.nhlstenden.carpool.repository.EmissionFactorRepository;
import com.nhlstenden.carpool.repository.LocationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ReferenceDataService
{
    private final LocationRepository locationRepository;
    private final EmissionFactorRepository emissionFactorRepository;

    public ReferenceDataService(EmissionFactorRepository emissionFactorRepository, LocationRepository locationRepository)
    {
        this.emissionFactorRepository = emissionFactorRepository;
        this.locationRepository = locationRepository;
    }

    public List<LocationResponse> getLocations()
    {
        List<LocationResponse> locations = new ArrayList<>();

        for (Location location : this.locationRepository.findAll(Sort.by("name")))
        {
            locations.add(new LocationResponse(location.getId(),
                    location.getName(),
                    location.getAddress()));
        }

        return locations;
    }

    public List<EmissionFactorResponse> getEmissionFactors()
    {
        List<EmissionFactorResponse> emissionFactors = new ArrayList<>();

        for (EmissionFactor emissionFactor : this.emissionFactorRepository.findAll(Sort.by("id")))
        {
            emissionFactors.add(new EmissionFactorResponse(emissionFactor.getId(),
                    emissionFactor.getFuelType(),
                    emissionFactor.getCo2GramsPerKm()));
        }

        return emissionFactors;
    }
}
