package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.enums.VehicleStatus;
import com.fuelpanda.fleet.enums.VehicleType;
import com.fuelpanda.fleet.entity.Vehicle;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleResponse {
    private Long id;
    private String licensePlate;
    private VehicleType vehicleType;
    private double capacityGallons;
    private VehicleStatus status;

    public static VehicleResponse from(Vehicle v) {
        return VehicleResponse.builder()
                .id(v.getId())
                .licensePlate(v.getLicensePlate())
                .vehicleType(v.getVehicleType())
                .capacityGallons(v.getCapacityGallons())
                .status(v.getStatus())
                .build();
    }
}
