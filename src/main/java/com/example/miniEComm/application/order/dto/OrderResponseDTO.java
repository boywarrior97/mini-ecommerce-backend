package com.example.miniEComm.application.order.dto;

import com.example.miniEComm.application.order.entity.Order;
import com.example.miniEComm.application.order.entity.OrderItem;
import com.example.miniEComm.application.order.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponseDTO(
    UUID id,
    UUID userId,
    BigDecimal totalAmount,
    OrderStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<OrderItemResponseDTO> items
) {

    public static OrderResponseDTO from(
            Order order,
            List<OrderItem> orderItems) {

        List<OrderItemResponseDTO> items = orderItems.stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                items
        );
    }
}