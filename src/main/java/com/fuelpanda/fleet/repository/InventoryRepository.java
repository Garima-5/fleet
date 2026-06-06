package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByLocationIdAndProductId(Long locationId, Long productId);
    List<Inventory> findByLocationId(Long locationId);
}
