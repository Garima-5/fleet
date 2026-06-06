package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.CompleteOrderItemRequest;
import com.fuelpanda.fleet.dto.CreateOrderRequest;
import com.fuelpanda.fleet.dto.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);
    OrderResponse getOrderById(Long id);
    List<OrderResponse> getOrdersByShift(Long shiftId);
    OrderResponse.OrderItemResponse completeOrderItem(Long orderItemId, CompleteOrderItemRequest request);
}
