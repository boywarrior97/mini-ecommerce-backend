package com.example.miniEComm.application.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductReservationDTO(
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        int quantity
) {}