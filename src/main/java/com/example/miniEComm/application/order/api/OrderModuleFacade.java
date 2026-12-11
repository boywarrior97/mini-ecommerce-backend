
package com.example.miniEComm.application.order.api;

import com.example.miniEComm.application.order.dto.CreateOrderRequestDTO;
import com.example.miniEComm.application.order.dto.OrderResponseDTO;
import com.example.miniEComm.application.order.service.OrderService;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class OrderModuleFacade implements OrderModuleInterface {

    private final OrderService orderService;

    public OrderModuleFacade(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public OrderResponseDTO createOrder(
            UUID userId,
            CreateOrderRequestDTO request) {
        return orderService.createOrder(userId, request);
    }

    @Override
    public OrderResponseDTO getOrder(
            UUID orderId,
            UUID userId) {
        return orderService.getOrder(orderId, userId);
    }

    @Override
    public List<OrderResponseDTO> getUserOrders(UUID userId) {
        return orderService.getUserOrders(userId);
    }

    @Override
    public OrderResponseDTO cancelOrder(
            UUID orderId,
            UUID userId) {
        return orderService.cancelOrder(orderId, userId);
    }
}
