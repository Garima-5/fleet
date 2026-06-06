package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Inventory;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InventoryResponse {
    private Long id;
    private Long locationId;
    private String locationName;
    private Long productId;
    private String productName;
    private String productUnit;
    private Double quantity;
    private LocalDateTime lastUpdated;

    public static InventoryResponse from(Inventory i) {
        return InventoryResponse.builder()
                .id(i.getId())
                .locationId(i.getLocation().getId())
                .locationName(i.getLocation().getName())
                .productId(i.getProduct().getId())
                .productName(i.getProduct().getName())
                .productUnit(i.getProduct().getUnit())
                .quantity(i.getQuantity())
                .lastUpdated(i.getLastUpdated())
                .build();
    }
}
