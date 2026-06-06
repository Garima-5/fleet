package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.Shift;
import com.fuelpanda.fleet.enums.ShiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByDriverId(Long driverId);
    List<Shift> findByDriverIdAndStatus(Long driverId, ShiftStatus status);
    Optional<Shift> findFirstByDriverIdAndStatus(Long driverId, ShiftStatus status); // active shift lookup
    List<Shift> findByStatus(ShiftStatus status);
}
