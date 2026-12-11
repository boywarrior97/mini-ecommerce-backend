package com.example.miniEComm.application.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record CreateOrderRequestDTO(

    @NotEmpty
    List<@Valid CreateOrderItemRequestDTO> items

) {}