package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.ShiftRequest;
import com.fuelpanda.fleet.dto.ShiftResponse;

import java.util.List;

public interface ShiftService {
    ShiftResponse createShift(ShiftRequest request);
    ShiftResponse startShift(Long shiftId);
    ShiftResponse endShift(Long shiftId);
    ShiftResponse getShiftById(Long shiftId);
    List<ShiftResponse> getShiftsByDriver(Long driverId);
}
