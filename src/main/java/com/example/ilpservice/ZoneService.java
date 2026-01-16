package com.example.ilpservice;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class ZoneService {

    private final RestTemplate restTemplate;

    private static final String CENTRAL_AREA_URL = "https://ilp-rest-2024.azurewebsites.net/centralArea";
    private static final String NO_FLY_ZONES_URL = "https://ilp-rest-2024.azurewebsites.net/noFlyZones";

    private InRegionModel.Region centralArea;
    private List<InRegionModel.Region> noFlyZones;

    public ZoneService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        fetchCentralArea();
        fetchNoFlyZones();
    }

    // Fetch the Central Area from the API
    private void fetchCentralArea() {
        centralArea = restTemplate.getForObject(CENTRAL_AREA_URL, InRegionModel.Region.class);
    }

    // Fetch No-Fly Zones from the API
    private void fetchNoFlyZones() {
        InRegionModel.Region[] noFlyZonesArray = restTemplate.getForObject(NO_FLY_ZONES_URL, InRegionModel.Region[].class);
        if (noFlyZonesArray != null) {
            noFlyZones = List.of(noFlyZonesArray);
        }
    }

    // Getter for Central Area
    public InRegionModel.Region getCentralArea() {
        return centralArea;
    }

    // Getter for No-Fly Zones
    public List<InRegionModel.Region> getNoFlyZones() {
        return noFlyZones;
    }

    // Optionally add a refresh method
    public void refreshData() {
        fetchCentralArea();
        fetchNoFlyZones();
    }
}