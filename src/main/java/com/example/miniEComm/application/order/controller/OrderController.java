
package com.example.miniEComm.application.order.controller;

import com.example.miniEComm.application.order.dto.CreateOrderRequestDTO;
import com.example.miniEComm.application.order.dto.OrderResponseDTO;
import com.example.miniEComm.application.order.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // CREATE ORDER
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrder(
            @Valid @RequestBody CreateOrderRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return orderService.createOrder(userId, request);
    }

    // GET ALL ORDERS FOR LOGGED-IN USER
    @GetMapping
    public List<OrderResponseDTO> getMyOrders(
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return orderService.getUserOrders(userId);
    }

    // GET ONE ORDER
    @GetMapping("/{orderId}")
    public OrderResponseDTO getOrder(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return orderService.getOrder(orderId, userId);
    }

    // CANCEL ORDER
    @PatchMapping("/{orderId}/cancel")
    public OrderResponseDTO cancelOrder(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return orderService.cancelOrder(orderId, userId);
    }
}
