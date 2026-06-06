package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.VehicleRequest;
import com.fuelpanda.fleet.dto.VehicleResponse;

import java.util.List;

public interface VehicleService {
    VehicleResponse createVehicle(VehicleRequest request);
    VehicleResponse updateVehicle(Long id, VehicleRequest request);
    VehicleResponse getVehicleById(Long id);
    List<VehicleResponse> getAllVehicles();
}
