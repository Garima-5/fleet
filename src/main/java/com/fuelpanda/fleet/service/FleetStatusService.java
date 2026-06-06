package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.GpsLocationResponse;
import com.fuelpanda.fleet.dto.GpsUpdateRequest;

import java.util.List;

public interface FleetStatusService {
    GpsLocationResponse recordLocation(GpsUpdateRequest request);
    List<GpsLocationResponse> getActiveFleetLocations();
    List<GpsLocationResponse> getLocationHistoryForShift(Long shiftId);
}
