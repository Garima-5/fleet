package com.fuelpanda.fleet.repository;

import com.fuelpanda.fleet.entity.Order;
import com.fuelpanda.fleet.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByShiftId(Long shiftId);
    List<Order> findByShiftIdAndStatus(Long shiftId, OrderStatus status);
}
