package com.fuelpanda.fleet.controller;

import com.fuelpanda.fleet.dto.ShiftRequest;
import com.fuelpanda.fleet.dto.ShiftResponse;
import com.fuelpanda.fleet.service.ShiftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    @PostMapping
    public ResponseEntity<ShiftResponse> createShift(@Valid @RequestBody ShiftRequest request) {
        return ResponseEntity.ok(shiftService.createShift(request));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<ShiftResponse> startShift(@PathVariable Long id) {
        return ResponseEntity.ok(shiftService.startShift(id));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<ShiftResponse> endShift(@PathVariable Long id) {
        return ResponseEntity.ok(shiftService.endShift(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShiftResponse> getShift(@PathVariable Long id) {
        return ResponseEntity.ok(shiftService.getShiftById(id));
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<ShiftResponse>> getShiftsByDriver(@PathVariable Long driverId) {
        return ResponseEntity.ok(shiftService.getShiftsByDriver(driverId));
    }
}
