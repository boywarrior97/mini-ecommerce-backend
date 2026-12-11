package com.example.miniEComm.application.product.api;

import com.example.miniEComm.application.product.dto.ProductResponseDTO;
import com.example.miniEComm.application.product.dto.ProductReservationDTO;
import com.example.miniEComm.application.product.entity.Product;
import com.example.miniEComm.application.product.enums.ProductStatus;
import com.example.miniEComm.application.product.service.ProductService;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class ProductModuleFacade implements ProductModuleInterface {

    private final ProductService productService;

    public ProductModuleFacade(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public ProductResponseDTO getProductById(UUID productId) {

        Product product = productService.getProductById(productId);

        BigDecimal sellingPrice = null;

        if (product.getStatus() == ProductStatus.ACTIVE
                && product.getStockQuantity() > 0) {
            sellingPrice = productService.getSellingPrice(productId);
        }

        return ProductResponseDTO.from(product, sellingPrice);
    }

    @Override
    public ProductReservationDTO reserveStock(
            UUID productId,
            int quantity) {

        return productService.reserveStock(productId, quantity);
    }

    @Override
    public void releaseStock(UUID productId, int quantity) {

        productService.releaseStock(productId, quantity);
    }
}