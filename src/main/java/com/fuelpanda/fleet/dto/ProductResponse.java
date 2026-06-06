package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Product;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String unit;
    private boolean isActive;

    public static ProductResponse from(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .unit(p.getUnit())
                .isActive(p.isActive())
                .build();
    }
}
