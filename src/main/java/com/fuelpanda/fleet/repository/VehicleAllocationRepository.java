package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.VehicleAllocation;
import com.fuelpanda.fleet.enums.AllocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleAllocationRepository extends JpaRepository<VehicleAllocation, Long> {

    // Used to enforce: one vehicle per day
    boolean existsByVehicleIdAndAllocationDate(Long vehicleId, LocalDate date);

    // Used to enforce: one active allocation per driver per day
    boolean existsByDriverIdAndAllocationDateAndStatus(Long driverId, LocalDate date, AllocationStatus status);

    Optional<VehicleAllocation> findByDriverIdAndAllocationDate(Long driverId, LocalDate date);

    List<VehicleAllocation> findByStatus(AllocationStatus status);
}
