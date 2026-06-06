package com.fuelpanda.fleet.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name; // "Diesel", "Petrol", "CNG"

    private String unit; // "gallons", "liters"

    // Soft delete — don't delete products, just deactivate
    // This preserves historical order data
    @Column(nullable = false)
    private boolean isActive = true;
}
