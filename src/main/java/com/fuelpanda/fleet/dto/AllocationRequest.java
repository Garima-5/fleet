package com.fuelpanda.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AllocationRequest {
    @NotNull private Long driverId;
    @NotNull private Long vehicleId;
    @NotNull private LocalDate date;
}
