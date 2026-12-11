
package com.example.miniEComm.application.order.service;

import com.example.miniEComm.application.order.dto.CreateOrderRequestDTO;
import com.example.miniEComm.application.order.dto.CreateOrderItemRequestDTO;
import com.example.miniEComm.application.order.dto.OrderResponseDTO;
import com.example.miniEComm.application.order.entity.Order;
import com.example.miniEComm.application.order.entity.OrderItem;
import com.example.miniEComm.application.order.enums.OrderStatus;
import com.example.miniEComm.application.order.exception.OrderNotFoundException;
import com.example.miniEComm.application.order.exception.OrderCannotBeCancelledException;
import com.example.miniEComm.application.order.repository.OrderRepository;
import com.example.miniEComm.application.order.repository.OrderItemRepository;

import com.example.miniEComm.application.product.api.ProductModuleInterface;
import com.example.miniEComm.application.product.dto.ProductReservationDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductModuleInterface productModuleInterface;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductModuleInterface productModuleInterface) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productModuleInterface = productModuleInterface;
    }

    // CREATE ORDER

    @Transactional
    public OrderResponseDTO createOrder(
            UUID userId,
            CreateOrderRequestDTO request) {

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one product");
        }

        // Combine duplicate product IDs.
        Map<UUID, Integer> requestedProducts = new LinkedHashMap<>();

        for (CreateOrderItemRequestDTO item : request.items()) {

            if (item.productId() == null
                    || item.quantity() == null
                    || item.quantity() <= 0) {
                throw new IllegalArgumentException(
                        "Each order item must have a product ID and positive quantity");
            }

            requestedProducts.merge(
                    item.productId(),
                    item.quantity(),
                    Math::addExact
            );
        }

        // Reserve products in a consistent order to reduce deadlocks.
        List<UUID> productIds = new ArrayList<>(requestedProducts.keySet());
        productIds.sort(Comparator.naturalOrder());

        Map<UUID, ProductReservationDTO> reservations =
                new LinkedHashMap<>();

        for (UUID productId : productIds) {

            ProductReservationDTO reservation =
                    productModuleInterface.reserveStock(
                            productId,
                            requestedProducts.get(productId)
                    );

            reservations.put(productId, reservation);
        }

        // Create the order after all reservations succeed.
        Order order = new Order(
                null,
                userId,
                BigDecimal.ZERO.setScale(2),
                OrderStatus.PENDING,
                null,
                null
        );

        order = orderRepository.save(order);

        // Create order items using the reserved price snapshots.
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO.setScale(2);

        for (UUID productId : productIds) {

            ProductReservationDTO reservation = reservations.get(productId);

            BigDecimal subtotal = reservation.unitPrice()
                    .multiply(BigDecimal.valueOf(reservation.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            OrderItem orderItem = new OrderItem(
                    null,
                    order.getId(),
                    reservation.productId(),
                    reservation.productName(),
                    reservation.quantity(),
                    reservation.unitPrice(),
                    subtotal
            );

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(subtotal);
        }

        orderItemRepository.saveAll(orderItems);

        order.setTotalAmount(totalAmount);
        order = orderRepository.save(order);

        return OrderResponseDTO.from(order, orderItems);
    }

    // GET SINGLE ORDER

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrder(UUID orderId, UUID userId) {

        Order order = getOwnedOrder(orderId, userId);

        List<OrderItem> items =
                orderItemRepository.findByOrderId(orderId);

        return OrderResponseDTO.from(order, items);
    }

    // GET ALL USER ORDERS

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getUserOrders(UUID userId) {

        List<Order> orders = orderRepository.findByUserId(userId);

        return orders.stream()
                .map(order -> {
                    List<OrderItem> items =
                            orderItemRepository.findByOrderId(order.getId());

                    return OrderResponseDTO.from(order, items);
                })
                .toList();
    }

    // CANCEL ORDER

    @Transactional
        public OrderResponseDTO cancelOrder(UUID orderId, UUID userId) {

        Order order = getOwnedOrderForUpdate(orderId, userId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
                List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
                return OrderResponseDTO.from(order, items);
        }

        if (order.getStatus() == OrderStatus.COMPLETED) {
                throw new OrderCannotBeCancelledException(
                "Completed orders cannot be cancelled"
                );
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);

        // Release stock in a consistent order to reduce deadlock risk.
        items.sort(Comparator.comparing(OrderItem::getProductId));

        for (OrderItem item : items) {
                productModuleInterface.releaseStock(
                item.getProductId(),
                item.getQuantity()
                );
        }

        order.setStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);

        return OrderResponseDTO.from(order, items);
        }

    // OWNERSHIP CHECK

    private Order getOwnedOrder(UUID orderId, UUID userId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found: " + orderId));

        if (!order.getUserId().equals(userId)) {
            throw new OrderNotFoundException(
                    "Order not found: " + orderId);
        }

        return order;
    }

    private Order getOwnedOrderForUpdate(UUID orderId, UUID userId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
                );

        if (!order.getUserId().equals(userId)) {
                throw new OrderNotFoundException("Order not found");
        }

        return order;
        }
}
