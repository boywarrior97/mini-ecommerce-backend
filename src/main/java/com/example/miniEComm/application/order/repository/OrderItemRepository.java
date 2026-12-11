package com.example.miniEComm.application.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.miniEComm.application.order.entity.OrderItem;

import java.util.List;
import java.util.UUID;


public interface OrderItemRepository extends JpaRepository<OrderItem, UUID>{
    List<OrderItem> findByOrderId(UUID orderId);
}
