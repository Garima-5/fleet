package com.fuelpanda.fleet.entity;

import com.fuelpanda.fleet.enums.LocationType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // HUB or TERMINAL — stored as string for DB readability
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LocationType type;

    private String address;

    private Double latitude;

    private Double longitude;
}
