package com.fuelpanda.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShiftRequest {
    @NotNull private Long driverId;
    @NotNull private Long allocationId;
}
