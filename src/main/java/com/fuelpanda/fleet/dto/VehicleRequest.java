package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.enums.VehicleStatus;
import com.fuelpanda.fleet.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class VehicleRequest {
    @NotBlank private String licensePlate;
    @NotNull  private VehicleType vehicleType;
    @Positive private double capacityGallons;
    @NotNull  private VehicleStatus status;
}
