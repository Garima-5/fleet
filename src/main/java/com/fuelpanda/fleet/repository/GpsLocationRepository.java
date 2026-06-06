package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.GpsLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GpsLocationRepository extends JpaRepository<GpsLocation, Long> {

    List<GpsLocation> findByShiftIdOrderByRecordedAtDesc(Long shiftId);

    // Latest location per vehicle — used for real-time fleet status
    // Using Spring Data method naming — generates correct SQL without JPQL LIMIT issue
    Optional<GpsLocation> findFirstByVehicleIdOrderByRecordedAtDesc(Long vehicleId);
}
