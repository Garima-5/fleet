package com.fuelpanda.fleet.controller;

import com.fuelpanda.fleet.dto.InventoryResponse;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.InventoryRepository;
import com.fuelpanda.fleet.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository inventoryRepository;
    private final LocationRepository locationRepository;

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {
        return ResponseEntity.ok(
                inventoryRepository.findAll().stream()
                        .map(InventoryResponse::from)
                        .toList()
        );
    }

    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<InventoryResponse>> getInventoryByLocation(@PathVariable Long locationId) {
        if (!locationRepository.existsById(locationId)) {
            throw new ResourceNotFoundException("Location not found: " + locationId);
        }
        return ResponseEntity.ok(
                inventoryRepository.findByLocationId(locationId).stream()
                        .map(InventoryResponse::from)
                        .toList()
        );
    }
}
