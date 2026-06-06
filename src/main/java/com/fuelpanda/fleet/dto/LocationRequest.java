package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.enums.LocationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LocationRequest {
    @NotBlank private String name;
    @NotNull  private LocationType type;
    private String address;
    private Double latitude;
    private Double longitude;
}
