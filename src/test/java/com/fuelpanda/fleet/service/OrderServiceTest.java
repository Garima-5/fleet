package com.fuelpanda.fleet.service;

import com.fuelpanda.fleet.dto.CompleteOrderItemRequest;
import com.fuelpanda.fleet.dto.OrderResponse;
import com.fuelpanda.fleet.entity.*;
import com.fuelpanda.fleet.enums.DeliveryStatus;
import com.fuelpanda.fleet.exception.BusinessException;
import com.fuelpanda.fleet.exception.ResourceNotFoundException;
import com.fuelpanda.fleet.repository.*;
import com.fuelpanda.fleet.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private ShiftRepository shiftRepository;
    @Mock private LocationRepository locationRepository;
    @Mock private ProductRepository productRepository;
    @Mock private InventoryRepository inventoryRepository;

    @InjectMocks private OrderServiceImpl orderService;

    private OrderItem pendingItem;
    private Location destination;
    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder().id(1L).name("Diesel").unit("gallons").build();
        destination = Location.builder().id(1L).name("Terminal A").build();

        Order order = Order.builder().id(1L).destination(destination).build();

        pendingItem = OrderItem.builder()
                .id(1L).order(order).product(product)
                .quantityAssigned(5000.0).status(DeliveryStatus.PENDING)
                .build();
    }

    // --- completeOrderItem: COMPLETED ---

    @Test
    void completeOrderItem_completed_updatesInventory() {
        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.COMPLETED);
        request.setQuantityDelivered(5000.0);

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));
        when(inventoryRepository.findByLocationIdAndProductId(1L, 1L)).thenReturn(Optional.empty());
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse.OrderItemResponse response = orderService.completeOrderItem(1L, request);

        assertThat(response.getStatus()).isEqualTo(DeliveryStatus.COMPLETED);
        assertThat(response.getQuantityDelivered()).isEqualTo(5000.0);
        verify(inventoryRepository, times(1)).save(any()); // inventory was updated
    }

    @Test
    void completeOrderItem_completed_addsToExistingInventory() {
        Inventory existing = Inventory.builder()
                .id(1L).location(destination).product(product).quantity(1000.0).build();

        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.COMPLETED);
        request.setQuantityDelivered(5000.0);

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));
        when(inventoryRepository.findByLocationIdAndProductId(1L, 1L)).thenReturn(Optional.of(existing));
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderItemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        orderService.completeOrderItem(1L, request);

        assertThat(existing.getQuantity()).isEqualTo(6000.0); // 1000 + 5000
    }

    @Test
    void completeOrderItem_failed_doesNotUpdateInventory() {
        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.FAILED);
        request.setFailureReason("Road blocked");

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));
        when(orderItemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse.OrderItemResponse response = orderService.completeOrderItem(1L, request);

        assertThat(response.getStatus()).isEqualTo(DeliveryStatus.FAILED);
        verify(inventoryRepository, never()).save(any()); // inventory must NOT be touched
    }

    // --- Edge cases ---

    @Test
    void completeOrderItem_itemNotFound_throwsResourceNotFoundException() {
        when(orderItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.completeOrderItem(99L, new CompleteOrderItemRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Order item not found");
    }

    @Test
    void completeOrderItem_alreadyCompleted_throwsBusinessException() {
        pendingItem.setStatus(DeliveryStatus.COMPLETED);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));

        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.COMPLETED);

        assertThatThrownBy(() -> orderService.completeOrderItem(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already");
    }

    @Test
    void completeOrderItem_completedWithoutQuantity_throwsBusinessException() {
        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.COMPLETED);
        request.setQuantityDelivered(null); // missing

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));

        assertThatThrownBy(() -> orderService.completeOrderItem(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("quantityDelivered");
    }

    @Test
    void completeOrderItem_failedWithoutReason_throwsBusinessException() {
        CompleteOrderItemRequest request = new CompleteOrderItemRequest();
        request.setStatus(DeliveryStatus.FAILED);
        request.setFailureReason(""); // blank

        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(pendingItem));

        assertThatThrownBy(() -> orderService.completeOrderItem(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("failureReason");
    }
}
