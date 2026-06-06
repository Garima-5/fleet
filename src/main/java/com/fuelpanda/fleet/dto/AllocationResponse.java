package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.VehicleAllocation;
import com.fuelpanda.fleet.enums.AllocationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class AllocationResponse {
    private Long id;
    private Long driverId;
    private String driverName;
    private Long vehicleId;
    private String licensePlate;
    private LocalDate allocationDate;
    private AllocationStatus status;

    public static AllocationResponse from(VehicleAllocation a) {
        return AllocationResponse.builder()
                .id(a.getId())
                .driverId(a.getDriver().getId())
                .driverName(a.getDriver().getName())
                .vehicleId(a.getVehicle().getId())
                .licensePlate(a.getVehicle().getLicensePlate())
                .allocationDate(a.getAllocationDate())
                .status(a.getStatus())
                .build();
    }
}
