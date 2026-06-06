package com.fuelpanda.fleet.controller;

import com.fuelpanda.fleet.dto.CompleteOrderItemRequest;
import com.fuelpanda.fleet.dto.CreateOrderRequest;
import com.fuelpanda.fleet.dto.OrderResponse;
import com.fuelpanda.fleet.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/shift/{shiftId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByShift(@PathVariable Long shiftId) {
        return ResponseEntity.ok(orderService.getOrdersByShift(shiftId));
    }

    @PostMapping("/items/{itemId}/complete")
    public ResponseEntity<OrderResponse.OrderItemResponse> completeOrderItem(
            @PathVariable Long itemId,
            @Valid @RequestBody CompleteOrderItemRequest request) {
        return ResponseEntity.ok(orderService.completeOrderItem(itemId, request));
    }
}
