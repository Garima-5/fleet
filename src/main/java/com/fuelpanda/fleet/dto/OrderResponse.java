package com.fuelpanda.fleet.dto;

import com.fuelpanda.fleet.entity.Order;
import com.fuelpanda.fleet.entity.OrderItem;
import com.fuelpanda.fleet.enums.DeliveryStatus;
import com.fuelpanda.fleet.enums.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private Long shiftId;
    private Long destinationId;
    private String destinationName;
    private LocalDate deliveryDate;
    private OrderStatus status;
    private String failureReason;
    private List<OrderItemResponse> items;

    @Data
    @Builder
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private Double quantityAssigned;
        private Double quantityDelivered;
        private DeliveryStatus status;
        private String failureReason;

        public static OrderItemResponse from(OrderItem i) {
            return OrderItemResponse.builder()
                    .id(i.getId())
                    .productId(i.getProduct().getId())
                    .productName(i.getProduct().getName())
                    .quantityAssigned(i.getQuantityAssigned())
                    .quantityDelivered(i.getQuantityDelivered())
                    .status(i.getStatus())
                    .failureReason(i.getFailureReason())
                    .build();
        }
    }

    public static OrderResponse from(Order o) {
        return OrderResponse.builder()
                .id(o.getId())
                .shiftId(o.getShift().getId())
                .destinationId(o.getDestination().getId())
                .destinationName(o.getDestination().getName())
                .deliveryDate(o.getDeliveryDate())
                .status(o.getStatus())
                .failureReason(o.getFailureReason())
                .items(o.getItems().stream().map(OrderItemResponse::from).toList())
                .build();
    }
}
