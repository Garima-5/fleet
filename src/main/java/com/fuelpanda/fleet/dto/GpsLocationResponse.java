package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.GpsLocation;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class GpsLocationResponse {
    private Long id;
    private Long vehicleId;
    private String licensePlate;
    private Long shiftId;
    private Double latitude;
    private Double longitude;
    private LocalDateTime recordedAt;

    public static GpsLocationResponse from(GpsLocation g) {
        return GpsLocationResponse.builder()
                .id(g.getId())
                .vehicleId(g.getVehicle().getId())
                .licensePlate(g.getVehicle().getLicensePlate())
                .shiftId(g.getShift().getId())
                .latitude(g.getLatitude())
                .longitude(g.getLongitude())
                .recordedAt(g.getRecordedAt())
                .build();
    }
}
