package com.example.miniEComm.application.product.dto;

import com.example.miniEComm.application.product.entity.Product;
import com.example.miniEComm.application.product.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponseDTO(
    UUID id,
    String name,
    String description,
    BigDecimal basePrice,
    BigDecimal sellingPrice,
    Integer stockQuantity,
    String category,
    ProductStatus status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

    public static ProductResponseDTO from(
            Product product,
            BigDecimal sellingPrice) {

        return new ProductResponseDTO(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getBasePrice(),
            sellingPrice,
            product.getStockQuantity(),
            product.getCategory(),
            product.getStatus(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}