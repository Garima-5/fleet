package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.LocationRequest;
import com.fuelpanda.fleet.dto.LocationResponse;

import java.util.List;

public interface LocationService {
    LocationResponse createLocation(LocationRequest request);
    LocationResponse updateLocation(Long id, LocationRequest request);
    LocationResponse getLocationById(Long id);
    List<LocationResponse> getAllLocations();
}
