package com.fuelpanda.fleet.service.impl;

import com.fuelpanda.fleet.dto.CompleteOrderItemRequest;
import com.fuelpanda.fleet.dto.CreateOrderRequest;
import com.fuelpanda.fleet.dto.OrderResponse;
import com.fuelpanda.fleet.entity.*;
import com.fuelpanda.fleet.enums.DeliveryStatus;
import com.fuelpanda.fleet.enums.OrderStatus;
import com.fuelpanda.fleet.entity.Order;
import com.fuelpanda.fleet.enums.ShiftStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.*;
import com.fuelpanda.fleet.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShiftRepository shiftRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Shift shift = shiftRepository.findById(request.getShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found: " + request.getShiftId()));

        // Orders can be assigned to SCHEDULED or IN_PROGRESS shifts
        if (shift.getStatus() == ShiftStatus.COMPLETED || shift.getStatus() == ShiftStatus.CANCELLED) {
            throw new BusinessException("Cannot add orders to a completed or cancelled shift");
        }

        Location destination = locationRepository.findById(request.getDestinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found: " + request.getDestinationId()));

        // Build order
        Order order = Order.builder()
                .shift(shift)
                .destination(destination)
                .deliveryDate(request.getDeliveryDate())
                .status(OrderStatus.ASSIGNED)
                .build();

        // Build order items
        List<OrderItem> items = request.getItems().stream().map(itemReq -> {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.getProductId()));

            return OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantityAssigned(itemReq.getQuantityAssigned())
                    .status(DeliveryStatus.PENDING)
                    .build();
        }).toList();

        order.getItems().addAll(items);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        return OrderResponse.from(findOrThrow(id));
    }

    @Override
    public List<OrderResponse> getOrdersByShift(Long shiftId) {
        return orderRepository.findByShiftId(shiftId).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Override
    @Transactional  // CRITICAL: delivery status + inventory must update atomically
    public OrderResponse.OrderItemResponse completeOrderItem(Long orderItemId, CompleteOrderItemRequest request) {
        OrderItem item = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Order item not found: " + orderItemId));

        if (item.getStatus() != DeliveryStatus.PENDING) {
            throw new BusinessException("Order item is already " + item.getStatus());
        }

        if (request.getStatus() == DeliveryStatus.COMPLETED) {
            if (request.getQuantityDelivered() == null || request.getQuantityDelivered() <= 0) {
                throw new BusinessException("quantityDelivered is required for COMPLETED status");
            }

            item.setStatus(DeliveryStatus.COMPLETED);
            item.setQuantityDelivered(request.getQuantityDelivered());

            // Update inventory — increase stock at destination
            updateInventory(item.getOrder().getDestination(), item.getProduct(), request.getQuantityDelivered());

        } else if (request.getStatus() == DeliveryStatus.FAILED) {
            if (request.getFailureReason() == null || request.getFailureReason().isBlank()) {
                throw new BusinessException("failureReason is required for FAILED status");
            }

            item.setStatus(DeliveryStatus.FAILED);
            item.setFailureReason(request.getFailureReason());
            // No inventory update on failure
        } else {
            throw new BusinessException("Status must be COMPLETED or FAILED");
        }

        OrderItem savedItem = orderItemRepository.save(item);

        // Update order status if all items are resolved (none pending)
        Order order = savedItem.getOrder();
        boolean allResolved = order.getItems().stream()
                .allMatch(i -> i.getStatus() == DeliveryStatus.COMPLETED || i.getStatus() == DeliveryStatus.FAILED);
        if (allResolved) {
            boolean anyCompleted = order.getItems().stream()
                    .anyMatch(i -> i.getStatus() == DeliveryStatus.COMPLETED);
            order.setStatus(anyCompleted ? OrderStatus.COMPLETED : OrderStatus.CANCELLED);
            orderRepository.save(order);
        }

        return OrderResponse.OrderItemResponse.from(savedItem);
    }

    private void updateInventory(Location location, Product product, Double quantity) {
        Inventory inventory = inventoryRepository
                .findByLocationIdAndProductId(location.getId(), product.getId())
                .orElseGet(() -> Inventory.builder()
                        .location(location)
                        .product(product)
                        .quantity(0.0)
                        .build()
                );

        inventory.setQuantity(inventory.getQuantity() + quantity);
        inventory.setLastUpdated(LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    private Order findOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
}
