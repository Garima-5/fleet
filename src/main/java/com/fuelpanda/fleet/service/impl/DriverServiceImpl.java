package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.DriverRequest;
import com.fuelpanda.fleet.dto.DriverResponse;
import com.fuelpanda.fleet.entity.Driver;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.DriverRepository;
import com.fuelpanda.fleet.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;

    @Override
    public DriverResponse createDriver(DriverRequest request) {
        Driver saved = driverRepository.save(
            Driver.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .licenseNumber(request.getLicenseNumber())
                .status(request.getStatus())
                .build()
        );
        return DriverResponse.from(saved);
    }

    @Override
    public DriverResponse updateDriver(Long id, DriverRequest request) {
        Driver driver = findOrThrow(id);
        driver.setName(request.getName());
        driver.setPhone(request.getPhone());
        driver.setLicenseNumber(request.getLicenseNumber());
        driver.setStatus(request.getStatus());
        return DriverResponse.from(driverRepository.save(driver));
    }

    @Override
    public DriverResponse getDriverById(Long id) {
        return DriverResponse.from(findOrThrow(id));
    }

    @Override
    public List<DriverResponse> getAllDrivers() {
        return driverRepository.findAll().stream()
                .map(DriverResponse::from)
                .toList();
    }

    private Driver findOrThrow(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));
    }
}
