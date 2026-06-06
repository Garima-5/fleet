package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.GpsLocationResponse;
import com.fuelpanda.fleet.dto.GpsUpdateRequest;
import com.fuelpanda.fleet.entity.*;
import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.GpsLocationRepository;
import com.fuelpanda.fleet.repository.ShiftRepository;
import com.fuelpanda.fleet.repository.VehicleRepository;
import com.fuelpanda.fleet.service.impl.FleetStatusServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FleetStatusServiceTest {

    @Mock private GpsLocationRepository gpsLocationRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private ShiftRepository shiftRepository;

    @InjectMocks private FleetStatusServiceImpl fleetStatusService;

    private Vehicle vehicle;
    private Shift activeShift;
    private GpsUpdateRequest validRequest;

    @BeforeEach
    void setUp() {
        vehicle = Vehicle.builder().id(1L).licensePlate("TN-01").build();

        VehicleAllocation allocation = VehicleAllocation.builder()
                .id(1L).vehicle(vehicle).build();

        activeShift = Shift.builder()
                .id(1L).vehicleAllocation(allocation)
                .status(ShiftStatus.IN_PROGRESS).build();

        validRequest = new GpsUpdateRequest();
        validRequest.setVehicleId(1L);
        validRequest.setShiftId(1L);
        validRequest.setLatitude(19.0760);
        validRequest.setLongitude(72.8777);
    }

    @Test
    void recordLocation_success() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(activeShift));
        when(gpsLocationRepository.save(any())).thenAnswer(inv -> {
            GpsLocation g = inv.getArgument(0);
            g = GpsLocation.builder()
                    .id(1L).vehicle(vehicle).shift(activeShift)
                    .latitude(19.0760).longitude(72.8777)
                    .recordedAt(LocalDateTime.now()).build();
            return g;
        });

        GpsLocationResponse response = fleetStatusService.recordLocation(validRequest);

        assertThat(response).isNotNull();
        assertThat(response.getLatitude()).isEqualTo(19.0760);
        assertThat(response.getLongitude()).isEqualTo(72.8777);
        verify(gpsLocationRepository, times(1)).save(any());
    }

    @Test
    void recordLocation_vehicleNotFound_throwsResourceNotFoundException() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fleetStatusService.recordLocation(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vehicle not found");
    }

    @Test
    void recordLocation_shiftNotFound_throwsResourceNotFoundException() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(shiftRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fleetStatusService.recordLocation(validRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Shift not found");
    }

    @Test
    void recordLocation_shiftNotActive_throwsBusinessException() {
        activeShift.setStatus(ShiftStatus.SCHEDULED);
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(activeShift));

        assertThatThrownBy(() -> fleetStatusService.recordLocation(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("IN_PROGRESS");
    }

    @Test
    void recordLocation_completedShift_throwsBusinessException() {
        activeShift.setStatus(ShiftStatus.COMPLETED);
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(activeShift));

        assertThatThrownBy(() -> fleetStatusService.recordLocation(validRequest))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void recordLocation_vehicleMismatch_throwsBusinessException() {
        Vehicle otherVehicle = Vehicle.builder().id(2L).licensePlate("TN-02").build();
        VehicleAllocation allocationWithOtherVehicle = VehicleAllocation.builder()
                .id(2L).vehicle(otherVehicle).build();
        activeShift.setVehicleAllocation(allocationWithOtherVehicle);

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(shiftRepository.findById(1L)).thenReturn(Optional.of(activeShift));

        assertThatThrownBy(() -> fleetStatusService.recordLocation(validRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("does not match");
    }

    @Test
    void getLocationHistoryForShift_returnsOrderedList() {
        GpsLocation ping1 = GpsLocation.builder().id(1L).vehicle(vehicle).shift(activeShift)
                .latitude(19.01).longitude(72.01).recordedAt(LocalDateTime.now().minusMinutes(10)).build();
        GpsLocation ping2 = GpsLocation.builder().id(2L).vehicle(vehicle).shift(activeShift)
                .latitude(19.02).longitude(72.02).recordedAt(LocalDateTime.now()).build();

        when(gpsLocationRepository.findByShiftIdOrderByRecordedAtDesc(1L))
                .thenReturn(List.of(ping2, ping1)); // latest first

        List<GpsLocationResponse> history = fleetStatusService.getLocationHistoryForShift(1L);

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getLatitude()).isEqualTo(19.02); // latest first
    }
}
