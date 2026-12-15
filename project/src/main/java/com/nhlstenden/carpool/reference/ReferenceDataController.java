package com.nhlstenden.carpool.reference;

import com.nhlstenden.carpool.repository.EmissionFactorRepository;
import com.nhlstenden.carpool.repository.LocationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReferenceDataController
{
    private final ReferenceDataService referenceDataService;

    public ReferenceDataController(ReferenceDataService referenceDataService)
    {
        this.referenceDataService = referenceDataService;
    }

    @GetMapping("/locations")
    public List<LocationResponse> getLocations()
    {
        return this.referenceDataService.getLocations();
    }

    @GetMapping("/emission-factors")
    public List<EmissionFactorResponse> getEmissionFactors()
    {
        return this.referenceDataService.getEmissionFactors();
    }
}
