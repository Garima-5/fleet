package com.fuelpanda.fleet.service;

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
import com.fuelpanda.fleet.service.impl.VehicleAllocationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleAllocationServiceTest {

    @Mock private VehicleAllocationRepository allocationRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private DriverRepository driverRepository;

    @InjectMocks private VehicleAllocationServiceImpl allocationService;

    private Driver activeDriver;
    private Vehicle availableVehicle;
    private AllocationRequest request;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();

        activeDriver = Driver.builder()
                .id(1L).name("John").phone("9999").licenseNumber("DL001")
                .status(DriverStatus.ACTIVE).build();

        availableVehicle = Vehicle.builder()
                .id(1L).licensePlate("TN-01").status(VehicleStatus.AVAILABLE).build();

        request = new AllocationRequest();
        request.setDriverId(1L);
        request.setVehicleId(1L);
        request.setDate(today);
    }

    @Test
    void allocateVehicle_success() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(activeDriver));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));
        when(allocationRepository.existsByVehicleIdAndAllocationDate(1L, today)).thenReturn(false);
        when(allocationRepository.existsByDriverIdAndAllocationDateAndStatus(1L, today, AllocationStatus.ACTIVE)).thenReturn(false);
        when(allocationRepository.save(any())).thenAnswer(inv -> {
            VehicleAllocation a = inv.getArgument(0);
            a = VehicleAllocation.builder()
                    .id(1L).driver(activeDriver).vehicle(availableVehicle)
                    .allocationDate(today).status(AllocationStatus.ACTIVE).build();
            return a;
        });

        AllocationResponse response = allocationService.allocateVehicle(request);

        assertThat(response).isNotNull();
        assertThat(response.getDriverId()).isEqualTo(1L);
        assertThat(response.getVehicleId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(AllocationStatus.ACTIVE);
        verify(allocationRepository, times(1)).save(any());
    }

    @Test
    void allocateVehicle_driverNotFound_throwsResourceNotFoundException() {
        when(driverRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> allocationService.allocateVehicle(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Driver not found");
    }

    @Test
    void allocateVehicle_inactiveDriver_throwsBusinessException() {
        activeDriver.setStatus(DriverStatus.INACTIVE);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(activeDriver));

        assertThatThrownBy(() -> allocationService.allocateVehicle(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not active");
    }

    @Test
    void allocateVehicle_vehicleNotAvailable_throwsBusinessException() {
        availableVehicle.setStatus(VehicleStatus.IN_USE);
        when(driverRepository.findById(1L)).thenReturn(Optional.of(activeDriver));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));

        assertThatThrownBy(() -> allocationService.allocateVehicle(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void allocateVehicle_vehicleAlreadyAllocated_throwsBusinessException() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(activeDriver));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));
        when(allocationRepository.existsByVehicleIdAndAllocationDate(1L, today)).thenReturn(true);

        assertThatThrownBy(() -> allocationService.allocateVehicle(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already allocated");
    }

    @Test
    void allocateVehicle_driverAlreadyAllocated_throwsBusinessException() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(activeDriver));
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(availableVehicle));
        when(allocationRepository.existsByVehicleIdAndAllocationDate(1L, today)).thenReturn(false);
        when(allocationRepository.existsByDriverIdAndAllocationDateAndStatus(1L, today, AllocationStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> allocationService.allocateVehicle(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Driver is already allocated");
    }
}
