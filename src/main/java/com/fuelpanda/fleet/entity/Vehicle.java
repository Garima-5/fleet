package com.fuelpanda.fleet.entity;

import com.fuelpanda.fleet.enums.VehicleStatus;
import com.fuelpanda.fleet.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "vehicles")
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String licensePlate;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    private double capacityGallons;

    @Enumerated(EnumType.STRING)
    private VehicleStatus status;
}
