
package com.example.miniEComm.application.product.controller;

import com.example.miniEComm.application.product.dto.CreateProductRequestDTO;
import com.example.miniEComm.application.product.dto.UpdateProductRequestDTO;
import com.example.miniEComm.application.product.dto.StockAdjustmentRequestDTO;
import com.example.miniEComm.application.product.dto.ProductResponseDTO;
import com.example.miniEComm.application.product.entity.Product;
import com.example.miniEComm.application.product.enums.ProductStatus;
import com.example.miniEComm.application.product.exception.ProductUnavailableException;
import com.example.miniEComm.application.product.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // CREATE

    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody CreateProductRequestDTO request) {

        Product product = new Product(
                null,
                request.name(),
                request.description(),
                request.basePrice(),
                request.stockQuantity(),
                request.category(),
                null,
                null,
                null
        );

        Product createdProduct = productService.createProduct(product);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponseDTO(createdProduct));
    }

    // READ

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {

        List<ProductResponseDTO> products =
                productService.getAllProducts()
                        .stream()
                        .map(this::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(
            @PathVariable UUID id) {

        Product product = productService.getProductById(id);

        return ResponseEntity.ok(toResponseDTO(product));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponseDTO>> searchProducts(
            @RequestParam String name) {

        List<ProductResponseDTO> products =
                productService.searchProducts(name)
                        .stream()
                        .map(this::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductResponseDTO>> getProductsByCategory(
            @PathVariable String category) {

        List<ProductResponseDTO> products =
                productService.getProductsByCategory(category)
                        .stream()
                        .map(this::toResponseDTO)
                        .toList();

        return ResponseEntity.ok(products);
    }

    // UPDATE

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequestDTO request) {

        Product updatedProduct = productService.updateProduct(
                id,
                request.name(),
                request.description(),
                request.basePrice(),
                request.category()
        );

        return ResponseEntity.ok(toResponseDTO(updatedProduct));
    }

    // STOCK MANAGEMENT

    @PatchMapping("/{id}/stock/add")
    public ResponseEntity<ProductResponseDTO> addStock(
            @PathVariable UUID id,
            @Valid @RequestBody StockAdjustmentRequestDTO request) {

        Product product = productService.addStock(id, request.quantity());

        return ResponseEntity.ok(toResponseDTO(product));
    }

    @PatchMapping("/{id}/stock/remove")
    public ResponseEntity<ProductResponseDTO> removeStock(
            @PathVariable UUID id,
            @Valid @RequestBody StockAdjustmentRequestDTO request) {

        Product product = productService.removeStock(id, request.quantity());

        return ResponseEntity.ok(toResponseDTO(product));
    }

    // DELISTING

    @PatchMapping("/{id}/delist")
    public ResponseEntity<ProductResponseDTO> delistProduct(
            @PathVariable UUID id) {

        Product product = productService.delistProduct(id);

        return ResponseEntity.ok(toResponseDTO(product));
    }

    @PatchMapping("/{id}/relist")
    public ResponseEntity<ProductResponseDTO> relistProduct(
            @PathVariable UUID id) {

        Product product = productService.relistProduct(id);

        return ResponseEntity.ok(toResponseDTO(product));
    }

    // RESPONSE MAPPING

    private ProductResponseDTO toResponseDTO(Product product) {

        BigDecimal sellingPrice = null;

        if (product.getStatus() == ProductStatus.ACTIVE
                && product.getStockQuantity() > 0) {

            try {
                sellingPrice =
                        productService.getSellingPrice(product.getId());
            } catch (ProductUnavailableException ignored) {
                // Product became unavailable while preparing the response.
            }
        }

        return ProductResponseDTO.from(product, sellingPrice);
    }
}
