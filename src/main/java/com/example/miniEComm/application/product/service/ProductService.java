
package com.example.miniEComm.application.product.service;

import com.example.miniEComm.application.product.dto.ProductReservationDTO;
import com.example.miniEComm.application.product.entity.Product;
import com.example.miniEComm.application.product.enums.ProductStatus;
import com.example.miniEComm.application.product.repository.ProductRepository;
import com.example.miniEComm.application.product.exception.ProductNotFoundException;
import com.example.miniEComm.application.product.exception.ProductUnavailableException;
import com.example.miniEComm.application.product.exception.InsufficientStockException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private static final int LOW_STOCK_THRESHOLD = 20;
    private static final BigDecimal LOW_STOCK_MULTIPLIER =
            new BigDecimal("1.20");

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // CREATE

    @Transactional
    public Product createProduct(Product product) {

        if (product.getStockQuantity() == 0) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        } else {
            product.setStatus(ProductStatus.ACTIVE);
        }

        return productRepository.save(product);
    }

    // READ

    @Transactional(readOnly = true)
    public Product getProductById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    // UPDATE PRODUCT DETAILS

    // UPDATE PRODUCT DETAILS

    @Transactional
    public Product updateProduct(
            UUID id,
            String name,
            String description,
            BigDecimal basePrice,
            String category) {

        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + id));

        product.setName(name);
        product.setDescription(description);
        product.setBasePrice(basePrice);
        product.setCategory(category);

        return productRepository.save(product);
    }
    // DYNAMIC PRICING

    @Transactional(readOnly = true)
    public BigDecimal getSellingPrice(UUID productId) {

        Product product = getProductById(productId);

        if (product.getStatus() != ProductStatus.ACTIVE
                || product.getStockQuantity() <= 0) {
            throw new ProductUnavailableException(
                    "Product is currently unavailable: " + productId);
        }

        return calculateSellingPrice(product);
    }

    private BigDecimal calculateSellingPrice(Product product) {

        if (product.getStockQuantity() <= LOW_STOCK_THRESHOLD) {
            return product.getBasePrice()
                    .multiply(LOW_STOCK_MULTIPLIER)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return product.getBasePrice();
    }

    // STOCK MANAGEMENT

   @Transactional
    public Product addStock(UUID productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        product.setStockQuantity(
                Math.addExact(product.getStockQuantity(), quantity));

        if (product.getStatus() == ProductStatus.OUT_OF_STOCK) {
            product.setStatus(ProductStatus.ACTIVE);
        }

        return productRepository.save(product);
    }

    @Transactional
    public Product removeStock(UUID productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock available for product: " + productId);
        }

        product.setStockQuantity(
                product.getStockQuantity() - quantity);

        if (product.getStockQuantity() == 0
                && product.getStatus() != ProductStatus.DELISTED) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        }

        return productRepository.save(product);
    }

    // STOCK RESERVATION

    @Transactional
    public ProductReservationDTO reserveStock(
            UUID productId,
            int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new ProductUnavailableException(
                    "Product is currently unavailable: " + productId);
        }

        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock available for product: " + productId);
        }

        // Calculate price using stock before reservation.
        BigDecimal sellingPrice = calculateSellingPrice(product);

        product.setStockQuantity(
                product.getStockQuantity() - quantity);

        if (product.getStockQuantity() == 0) {
            product.setStatus(ProductStatus.OUT_OF_STOCK);
        }

        productRepository.save(product);

        return new ProductReservationDTO(
                product.getId(),
                product.getName(),
                sellingPrice,
                quantity
        );
    }

    @Transactional
    public Product releaseStock(UUID productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        product.setStockQuantity(
                Math.addExact(product.getStockQuantity(), quantity));

        if (product.getStatus() == ProductStatus.OUT_OF_STOCK) {
            product.setStatus(ProductStatus.ACTIVE);
        }

        return productRepository.save(product);
    }

    // DELISTING

    @Transactional
    public Product delistProduct(UUID productId) {

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        product.setStatus(ProductStatus.DELISTED);

        return productRepository.save(product);
    }

    @Transactional
    public Product relistProduct(UUID productId) {

        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId));

        if (product.getStockQuantity() <= 0) {
            throw new ProductUnavailableException(
                    "Cannot relist a product with no stock: " + productId);
        }

        product.setStatus(ProductStatus.ACTIVE);

        return productRepository.save(product);
    }

    // INTERNAL PURCHASE RESULT

    public record ProductReservation(
            UUID productId,
            String productName,
            BigDecimal unitPrice,
            int quantity
    ) {}
}
