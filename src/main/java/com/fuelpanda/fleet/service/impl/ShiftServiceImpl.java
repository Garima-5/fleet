package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.ShiftRequest;
import com.fuelpanda.fleet.dto.ShiftResponse;
import com.fuelpanda.fleet.entity.Driver;
import com.fuelpanda.fleet.entity.Shift;
import com.fuelpanda.fleet.entity.Vehicle;
import com.fuelpanda.fleet.entity.VehicleAllocation;
import com.fuelpanda.fleet.enums.AllocationStatus;
import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.enums.VehicleStatus;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.DriverRepository;
import com.fuelpanda.fleet.repository.ShiftRepository;
import com.fuelpanda.fleet.repository.VehicleAllocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl implements com.fuelpanda.fleet.service.ShiftService {

    private final ShiftRepository shiftRepository;
    private final DriverRepository driverRepository;
    private final VehicleAllocationRepository allocationRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public ShiftResponse createShift(ShiftRequest request) {
        Driver driver = driverRepository.findById(request.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + request.getDriverId()));

        VehicleAllocation allocation = allocationRepository.findById(request.getAllocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found: " + request.getAllocationId()));

        // Allocation must belong to this driver
        if (!allocation.getDriver().getId().equals(request.getDriverId())) {
            throw new BusinessException("Allocation does not belong to this driver");
        }

        // Allocation must be active
        if (allocation.getStatus() != AllocationStatus.ACTIVE) {
            throw new BusinessException("Vehicle allocation is not active");
        }

        // Driver must not already have an active or scheduled shift
        boolean hasExistingShift = shiftRepository.findByDriverId(driver.getId()).stream()
                .anyMatch(s -> s.getStatus() == ShiftStatus.SCHEDULED || s.getStatus() == ShiftStatus.IN_PROGRESS);
        if (hasExistingShift) {
            throw new BusinessException("Driver already has an active or scheduled shift");
        }

        Shift saved = shiftRepository.save(
                Shift.builder()
                        .driver(driver)
                        .vehicleAllocation(allocation)
                        .status(ShiftStatus.SCHEDULED)
                        .build()
        );

        return ShiftResponse.from(saved);
    }

    @Override
    public ShiftResponse startShift(Long shiftId) {
        Shift shift = findOrThrow(shiftId);

        if (shift.getStatus() != ShiftStatus.SCHEDULED) {
            throw new BusinessException("Only SCHEDULED shifts can be started. Current status: " + shift.getStatus());
        }

        shift.setStatus(ShiftStatus.IN_PROGRESS);
        shift.setStartTime(LocalDateTime.now());

        return ShiftResponse.from(shiftRepository.save(shift));
    }

    @Override
    @Transactional
    public ShiftResponse endShift(Long shiftId) {
        Shift shift = findOrThrow(shiftId);

        if (shift.getStatus() != ShiftStatus.IN_PROGRESS) {
            throw new BusinessException("Only IN_PROGRESS shifts can be ended. Current status: " + shift.getStatus());
        }

        shift.setStatus(ShiftStatus.COMPLETED);
        shift.setEndTime(LocalDateTime.now());

        // Release the vehicle back to AVAILABLE
        Vehicle vehicle = shift.getVehicleAllocation().getVehicle();
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);

        // Release the allocation
        shift.getVehicleAllocation().setStatus(AllocationStatus.RELEASED);
        allocationRepository.save(shift.getVehicleAllocation());

        // Note: incomplete orders remain as PENDING — admin can reassign them
        // This is a documented assumption in DECISIONS.md

        return ShiftResponse.from(shiftRepository.save(shift));
    }

    @Override
    public ShiftResponse getShiftById(Long shiftId) {
        return ShiftResponse.from(findOrThrow(shiftId));
    }

    @Override
    public List<ShiftResponse> getShiftsByDriver(Long driverId) {
        return shiftRepository.findByDriverId(driverId).stream()
                .map(ShiftResponse::from)
                .toList();
    }

    private Shift findOrThrow(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found: " + id));
    }
}
