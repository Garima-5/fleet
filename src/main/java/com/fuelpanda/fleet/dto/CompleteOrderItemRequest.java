package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.enums.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CompleteOrderItemRequest {
    @NotNull private DeliveryStatus status; // COMPLETED or FAILED
    private Double quantityDelivered;       // required if COMPLETED
    private String failureReason;           // required if FAILED
}
