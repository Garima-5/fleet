package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.enums.DriverStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DriverRequest {
    @NotBlank private String name;
    @NotBlank private String phone;
    @NotBlank private String licenseNumber;
    @NotNull  private DriverStatus status;
}
