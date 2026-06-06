package com.fuelpanda.fleet.controller;

import com.fuelpanda.fleet.dto.GpsLocationResponse;
import com.fuelpanda.fleet.dto.GpsUpdateRequest;
import com.fuelpanda.fleet.service.FleetStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fleet")
@RequiredArgsConstructor
public class FleetStatusController {

    private final FleetStatusService fleetStatusService;

    @PostMapping("/location")
    public ResponseEntity<GpsLocationResponse> recordLocation(@Valid @RequestBody GpsUpdateRequest request) {
        return ResponseEntity.ok(fleetStatusService.recordLocation(request));
    }

    @GetMapping("/status")
    public ResponseEntity<List<GpsLocationResponse>> getFleetStatus() {
        return ResponseEntity.ok(fleetStatusService.getActiveFleetLocations());
    }

    @GetMapping("/shift/{shiftId}/history")
    public ResponseEntity<List<GpsLocationResponse>> getLocationHistory(@PathVariable Long shiftId) {
        return ResponseEntity.ok(fleetStatusService.getLocationHistoryForShift(shiftId));
    }
}
