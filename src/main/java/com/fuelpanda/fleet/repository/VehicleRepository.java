package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.Vehicle;
import com.fuelpanda.fleet.enums.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    List<Vehicle> findByStatus(VehicleStatus status);
}
