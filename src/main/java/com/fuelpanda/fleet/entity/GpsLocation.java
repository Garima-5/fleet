package com.fuelpanda.fleet.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "gps_locations",
    // Index for the two most common queries:
    // 1. "Get all pings for this shift" — shift_id
    // 2. "Get latest location for all active vehicles" — vehicle_id + timestamp
    indexes = {
        @Index(name = "idx_gps_shift_id", columnList = "shift_id"),
        @Index(name = "idx_gps_vehicle_timestamp", columnList = "vehicle_id, recorded_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GpsLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;
}
