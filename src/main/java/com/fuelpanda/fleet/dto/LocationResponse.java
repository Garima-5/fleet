package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Location;
import com.fuelpanda.fleet.enums.LocationType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationResponse {
    private Long id;
    private String name;
    private LocationType type;
    private String address;
    private Double latitude;
    private Double longitude;

    public static LocationResponse from(Location l) {
        return LocationResponse.builder()
                .id(l.getId())
                .name(l.getName())
                .type(l.getType())
                .address(l.getAddress())
                .latitude(l.getLatitude())
                .longitude(l.getLongitude())
                .build();
    }
}
