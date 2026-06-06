package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.ShiftRequest;
import com.fuelpanda.fleet.dto.ShiftResponse;
import com.fuelpanda.fleet.entity.*;
import com.fuelpanda.fleet.enums.AllocationStatus;
import com.fuelpanda.fleet.enums.DriverStatus;
import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.DriverRepository;
import com.fuelpanda.fleet.repository.ShiftRepository;
import com.fuelpanda.fleet.repository.VehicleAllocationRepository;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.service.impl.ShiftServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock private ShiftRepository shiftRepository;
    @Mock private DriverRepository driverRepository;
    @Mock private VehicleAllocationRepository allocationRepository;
    @Mock private VehicleRepository vehicleRepository;

    @InjectMocks private ShiftServiceImpl shiftService;

    private Driver driver;
    private VehicleAllocation allocation;
    private Shift scheduledShift;
    private Shift inProgressShift;

    @BeforeEach
    void setUp() {
        driver = Driver.builder().id(1L).name("John").status(DriverStatus.ACTIVE).build();

        Vehicle vehicle = Vehicle.builder().id(1L).licensePlate("TN-01").build();
        allocation = VehicleAllocation.builder()
                .id(1L).driver(driver).vehicle(vehicle)
                .allocationDate(LocalDate.now()).status(AllocationStatus.ACTIVE).build();

        scheduledShift = Shift.builder()
                .id(1L).driver(driver).vehicleAllocation(allocation)
                .status(ShiftStatus.SCHEDULED).build();

        inProgressShift = Shift.builder()
                .id(2L).driver(driver).vehicleAllocation(allocation)
                .status(ShiftStatus.IN_PROGRESS).build();
    }

    @Test
    void createShift_success() {
        ShiftRequest request = new ShiftRequest();
        request.setDriverId(1L);
        request.setAllocationId(1L);

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(allocationRepository.findById(1L)).thenReturn(Optional.of(allocation));
        when(shiftRepository.findByDriverId(1L)).thenReturn(Collections.emptyList());
        when(shiftRepository.save(any())).thenReturn(scheduledShift);

        ShiftResponse response = shiftService.createShift(request);

        assertThat(response.getStatus()).isEqualTo(ShiftStatus.SCHEDULED);
    }

    @Test
    void createShift_driverNotFound_throwsResourceNotFoundException() {
        ShiftRequest request = new ShiftRequest();
        request.setDriverId(99L);
        request.setAllocationId(1L);

        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shiftService.createShift(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createShift_allocationBelongsToDifferentDriver_throwsBusinessException() {
        Driver otherDriver = Driver.builder().id(2L).name("Jane").status(DriverStatus.ACTIVE).build();
        allocation.setDriver(otherDriver);

        ShiftRequest request = new ShiftRequest();
        request.setDriverId(1L);
        request.setAllocationId(1L);

        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(allocationRepository.findById(1L)).thenReturn(Optional.of(allocation));

        assertThatThrownBy(() -> shiftService.createShift(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("does not belong");
    }

    @Test
    void startShift_success() {
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(scheduledShift));
        when(shiftRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ShiftResponse response = shiftService.startShift(1L);

        assertThat(response.getStatus()).isEqualTo(ShiftStatus.IN_PROGRESS);
        assertThat(response.getStartTime()).isNotNull();
    }

    @Test
    void startShift_alreadyInProgress_throwsBusinessException() {
        when(shiftRepository.findById(2L)).thenReturn(Optional.of(inProgressShift));

        assertThatThrownBy(() -> shiftService.startShift(2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("SCHEDULED");
    }

    @Test
    void endShift_success() {
        when(shiftRepository.findById(2L)).thenReturn(Optional.of(inProgressShift));
        when(shiftRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ShiftResponse response = shiftService.endShift(2L);

        assertThat(response.getStatus()).isEqualTo(ShiftStatus.COMPLETED);
        assertThat(response.getEndTime()).isNotNull();
    }

    @Test
    void endShift_notInProgress_throwsBusinessException() {
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(scheduledShift));

        assertThatThrownBy(() -> shiftService.endShift(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("IN_PROGRESS");
    }
}
