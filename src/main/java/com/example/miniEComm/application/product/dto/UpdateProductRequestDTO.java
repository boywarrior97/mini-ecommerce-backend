package com.example.miniEComm.application.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateProductRequestDTO(

    @NotBlank
    @Size(max = 150)
    String name,

    @Size(max = 1000)
    String description,

    @NotNull
    @Positive
    @Digits(integer = 10, fraction = 2)
    BigDecimal basePrice,

    @NotBlank
    @Size(max = 100)
    String category

) {}