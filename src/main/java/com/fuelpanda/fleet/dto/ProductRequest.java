package com.fuelpanda.fleet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductRequest {
    @NotBlank private String name;
    @NotBlank private String unit;
}
