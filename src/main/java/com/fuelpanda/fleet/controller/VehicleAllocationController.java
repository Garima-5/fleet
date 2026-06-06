package com.fuelpanda.fleet.controller;

import com.fuelpanda.fleet.dto.AllocationRequest;
import com.fuelpanda.fleet.dto.AllocationResponse;
import com.fuelpanda.fleet.service.VehicleAllocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
public class VehicleAllocationController {

    private final VehicleAllocationService allocationService;

    @PostMapping
    public ResponseEntity<AllocationResponse> allocateVehicle(@Valid @RequestBody AllocationRequest request) {
        return ResponseEntity.ok(allocationService.allocateVehicle(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AllocationResponse> getAllocation(@PathVariable Long id) {
        return ResponseEntity.ok(allocationService.getAllocationById(id));
    }

    @GetMapping
    public ResponseEntity<List<AllocationResponse>> getActiveAllocations() {
        return ResponseEntity.ok(allocationService.getActiveAllocations());
    }
}
