package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Driver;
import com.fuelpanda.fleet.enums.DriverStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DriverResponse {
    private Long id;
    private String name;
    private String phone;
    private String licenseNumber;
    private DriverStatus status;

    public static DriverResponse from(Driver d) {
        return DriverResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .phone(d.getPhone())
                .licenseNumber(d.getLicenseNumber())
                .status(d.getStatus())
                .build();
    }
}
