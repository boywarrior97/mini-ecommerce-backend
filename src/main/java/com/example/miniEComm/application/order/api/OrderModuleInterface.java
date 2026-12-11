
package com.example.miniEComm.application.order.api;

import com.example.miniEComm.application.order.dto.CreateOrderRequestDTO;
import com.example.miniEComm.application.order.dto.OrderResponseDTO;

import java.util.List;
import java.util.UUID;

public interface OrderModuleInterface {

    OrderResponseDTO createOrder(
        UUID userId,
        CreateOrderRequestDTO request
    );

    OrderResponseDTO getOrder(
        UUID orderId,
        UUID userId
    );

    List<OrderResponseDTO> getUserOrders(UUID userId);

    OrderResponseDTO cancelOrder(
        UUID orderId,
        UUID userId
    );
}
