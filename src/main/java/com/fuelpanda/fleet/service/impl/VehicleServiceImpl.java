package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.VehicleRequest;
import com.fuelpanda.fleet.dto.VehicleResponse;
import com.fuelpanda.fleet.entity.Vehicle;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Override
    public VehicleResponse createVehicle(VehicleRequest request) {
        Vehicle saved = vehicleRepository.save(
            Vehicle.builder()
                .licensePlate(request.getLicensePlate())
                .vehicleType(request.getVehicleType())
                .capacityGallons(request.getCapacityGallons())
                .status(request.getStatus())
                .build()
        );
        return VehicleResponse.from(saved);
    }

    @Override
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        Vehicle vehicle = findOrThrow(id);
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setCapacityGallons(request.getCapacityGallons());
        vehicle.setStatus(request.getStatus());
        return VehicleResponse.from(vehicleRepository.save(vehicle));
    }

    @Override
    public VehicleResponse getVehicleById(Long id) {
        return VehicleResponse.from(findOrThrow(id));
    }

    @Override
    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(VehicleResponse::from)
                .toList();
    }

    private Vehicle findOrThrow(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
    }
}
