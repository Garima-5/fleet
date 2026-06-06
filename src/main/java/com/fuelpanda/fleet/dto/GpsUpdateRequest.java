package com.fuelpanda.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GpsUpdateRequest {
    @NotNull private Long vehicleId;
    @NotNull private Long shiftId;
    @NotNull private Double latitude;
    @NotNull private Double longitude;
}
