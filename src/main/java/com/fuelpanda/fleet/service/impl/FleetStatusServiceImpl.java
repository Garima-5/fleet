package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.GpsLocationResponse;
import com.fuelpanda.fleet.dto.GpsUpdateRequest;
import com.fuelpanda.fleet.entity.GpsLocation;
import com.fuelpanda.fleet.entity.Shift;
import com.fuelpanda.fleet.entity.Vehicle;
import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.GpsLocationRepository;
import com.fuelpanda.fleet.repository.ShiftRepository;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.service.FleetStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FleetStatusServiceImpl implements FleetStatusService {

    private final GpsLocationRepository gpsLocationRepository;
    private final VehicleRepository vehicleRepository;
    private final ShiftRepository shiftRepository;

    @Override
    public GpsLocationResponse recordLocation(GpsUpdateRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.getVehicleId()));

        Shift shift = shiftRepository.findById(request.getShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found: " + request.getShiftId()));

        // Only accept GPS pings for active shifts
        if (shift.getStatus() != ShiftStatus.IN_PROGRESS) {
            throw new BusinessException("GPS updates only accepted for IN_PROGRESS shifts");
        }

        // Shift must belong to this vehicle
        if (!shift.getVehicleAllocation().getVehicle().getId().equals(request.getVehicleId())) {
            throw new BusinessException("Vehicle does not match the shift's allocated vehicle");
        }

        GpsLocation saved = gpsLocationRepository.save(
                GpsLocation.builder()
                        .vehicle(vehicle)
                        .shift(shift)
                        .latitude(request.getLatitude())
                        .longitude(request.getLongitude())
                        .recordedAt(LocalDateTime.now())
                        .build()
        );

        return GpsLocationResponse.from(saved);
    }

    @Override
    public List<GpsLocationResponse> getActiveFleetLocations() {
        // Get all active (IN_PROGRESS) shifts, then fetch latest GPS ping per vehicle
        return shiftRepository.findByStatus(ShiftStatus.IN_PROGRESS).stream()
                .map(shift -> gpsLocationRepository
                        .findFirstByVehicleIdOrderByRecordedAtDesc(shift.getVehicleAllocation().getVehicle().getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(GpsLocationResponse::from)
                .toList();
    }

    @Override
    public List<GpsLocationResponse> getLocationHistoryForShift(Long shiftId) {
        return gpsLocationRepository.findByShiftIdOrderByRecordedAtDesc(shiftId).stream()
                .map(GpsLocationResponse::from)
                .toList();
    }
}
