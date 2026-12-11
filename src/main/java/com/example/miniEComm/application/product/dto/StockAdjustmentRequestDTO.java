package com.example.miniEComm.application.product.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockAdjustmentRequestDTO(

    @NotNull
    @Positive
    Integer quantity

) {}