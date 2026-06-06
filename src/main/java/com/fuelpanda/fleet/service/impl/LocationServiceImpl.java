package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.LocationRequest;
import com.fuelpanda.fleet.dto.LocationResponse;
import com.fuelpanda.fleet.entity.Location;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.LocationRepository;
import com.fuelpanda.fleet.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    @Override
    public LocationResponse createLocation(LocationRequest request) {
        Location saved = locationRepository.save(
            Location.builder()
                .name(request.getName())
                .type(request.getType())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build()
        );
        return LocationResponse.from(saved);
    }

    @Override
    public LocationResponse updateLocation(Long id, LocationRequest request) {
        Location location = findOrThrow(id);
        location.setName(request.getName());
        location.setType(request.getType());
        location.setAddress(request.getAddress());
        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        return LocationResponse.from(locationRepository.save(location));
    }

    @Override
    public LocationResponse getLocationById(Long id) {
        return LocationResponse.from(findOrThrow(id));
    }

    @Override
    public List<LocationResponse> getAllLocations() {
        return locationRepository.findAll().stream()
                .map(LocationResponse::from)
                .toList();
    }

    private Location findOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + id));
    }
}
