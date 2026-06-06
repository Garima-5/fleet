package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.AllocationRequest;
import com.fuelpanda.fleet.dto.AllocationResponse;
import com.fuelpanda.fleet.entity.Driver;
import com.fuelpanda.fleet.entity.Vehicle;
import com.fuelpanda.fleet.entity.VehicleAllocation;
import com.fuelpanda.fleet.enums.AllocationStatus;
import com.fuelpanda.fleet.enums.DriverStatus;
import com.fuelpanda.fleet.enums.VehicleStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.DriverRepository;
import com.fuelpanda.fleet.repository.VehicleAllocationRepository;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.service.VehicleAllocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleAllocationServiceImpl implements VehicleAllocationService {

    private final VehicleAllocationRepository allocationRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    @Override
    @Transactional
    public AllocationResponse allocateVehicle(AllocationRequest request) {
        Driver driver = driverRepository.findById(request.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + request.getDriverId()));

        if (driver.getStatus() != DriverStatus.ACTIVE) {
            throw new BusinessException("Driver is not active");
        }

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.getVehicleId()));

        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new BusinessException("Vehicle is not available");
        }

        if (allocationRepository.existsByVehicleIdAndAllocationDate(request.getVehicleId(), request.getDate())) {
            throw new BusinessException("Vehicle is already allocated for this date");
        }

        if (allocationRepository.existsByDriverIdAndAllocationDateAndStatus(request.getDriverId(), request.getDate(), AllocationStatus.ACTIVE)) {
            throw new BusinessException("Driver is already allocated for this date");
        }

        // Mark vehicle as IN_USE
        vehicle.setStatus(VehicleStatus.IN_USE);
        vehicleRepository.save(vehicle);

        VehicleAllocation saved = allocationRepository.save(
                VehicleAllocation.builder()
                        .driver(driver)
                        .vehicle(vehicle)
                        .allocationDate(request.getDate())
                        .status(AllocationStatus.ACTIVE)
                        .build()
        );

        return AllocationResponse.from(saved);
    }

    @Override
    public AllocationResponse getAllocationById(Long id) {
        VehicleAllocation allocation = allocationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found: " + id));
        return AllocationResponse.from(allocation);
    }

    @Override
    public List<AllocationResponse> getActiveAllocations() {
        return allocationRepository.findByStatus(AllocationStatus.ACTIVE).stream()
                .map(AllocationResponse::from)
                .toList();
    }
}
