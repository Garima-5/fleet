package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.Location;
import com.fuelpanda.fleet.enums.LocationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByType(LocationType type);
}
