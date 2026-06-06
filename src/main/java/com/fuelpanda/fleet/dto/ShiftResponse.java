package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Shift;
import com.fuelpanda.fleet.enums.ShiftStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ShiftResponse {
    private Long id;
    private Long driverId;
    private String driverName;
    private Long vehicleId;
    private String licensePlate;
    private LocalDate allocationDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ShiftStatus status;
    private List<OrderResponse> orders; // driver needs to see orders with shift

    public static ShiftResponse from(Shift s) {
        return ShiftResponse.builder()
                .id(s.getId())
                .driverId(s.getDriver().getId())
                .driverName(s.getDriver().getName())
                .vehicleId(s.getVehicleAllocation().getVehicle().getId())
                .licensePlate(s.getVehicleAllocation().getVehicle().getLicensePlate())
                .allocationDate(s.getVehicleAllocation().getAllocationDate())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .status(s.getStatus())
                .orders(s.getOrders() != null
                        ? s.getOrders().stream().map(OrderResponse::from).toList()
                        : List.of())
                .build();
    }
}
