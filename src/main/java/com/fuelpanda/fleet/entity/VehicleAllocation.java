package com.fuelpanda.fleet.entity;

import com.fuelpanda.fleet.enums.AllocationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "vehicle_allocations",
    // THIS IS THE KEY CONSTRAINT — one vehicle per day, enforced at DB level
    // Even if two admins try simultaneously, the DB will reject the second insert
    uniqueConstraints = @UniqueConstraint(
        name = "uk_vehicle_allocation_date",
        columnNames = {"vehicle_id", "allocation_date"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    // DATE only — not datetime. Business rule: one vehicle per driver per DAY
    @Column(nullable = false)
    private LocalDate allocationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AllocationStatus status;
}
