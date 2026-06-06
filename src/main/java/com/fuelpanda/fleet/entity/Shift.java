package com.fuelpanda.fleet.entity;

import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.entity.Order;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shifts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Denormalized for query convenience — "get all shifts for driver" without extra JOIN
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    // The allocation that authorized this shift
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_allocation_id", nullable = false)
    private VehicleAllocation vehicleAllocation;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftStatus status;

    @OneToMany(mappedBy = "shift", fetch = FetchType.EAGER)
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
}
