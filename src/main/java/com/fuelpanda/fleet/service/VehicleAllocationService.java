package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.AllocationRequest;
import com.fuelpanda.fleet.dto.AllocationResponse;

import java.util.List;

public interface VehicleAllocationService {
    AllocationResponse allocateVehicle(AllocationRequest request);
    AllocationResponse getAllocationById(Long id);
    List<AllocationResponse> getActiveAllocations();
}
