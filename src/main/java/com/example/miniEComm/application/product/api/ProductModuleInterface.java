package com.example.miniEComm.application.product.api;

import com.example.miniEComm.application.product.dto.ProductResponseDTO;
import com.example.miniEComm.application.product.dto.ProductReservationDTO;

import java.util.UUID;

public interface ProductModuleInterface {

    ProductResponseDTO getProductById(UUID productId);

    ProductReservationDTO reserveStock(UUID productId, int quantity);

    void releaseStock(UUID productId, int quantity);
}