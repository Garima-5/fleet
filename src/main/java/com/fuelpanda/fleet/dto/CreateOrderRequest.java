package com.fuelpanda.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotNull private Long shiftId;
    @NotNull private Long destinationId;
    @NotNull private LocalDate deliveryDate;
    @NotNull private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull private Long productId;
        @NotNull private Double quantityAssigned;
    }
}
