package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.DriverRequest;
import com.fuelpanda.fleet.dto.DriverResponse;

import java.util.List;

public interface DriverService {
    DriverResponse createDriver(DriverRequest request);
    DriverResponse updateDriver(Long id, DriverRequest request);
    DriverResponse getDriverById(Long id);
    List<DriverResponse> getAllDrivers();
}
