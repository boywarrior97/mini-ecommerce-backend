package com.example.miniEComm.application.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record CreateOrderItemRequestDTO(

    @NotNull
    UUID productId,

    @NotNull
    @Positive
    Integer quantity

) {}