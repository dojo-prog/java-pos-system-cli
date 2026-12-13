package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Product;
import com.doj0.dto.product.CreateProductDto;
import com.doj0.dto.product.FilterProductDto;
import com.doj0.dto.product.UpdateProductDto;
import com.doj0.exception.DuplicateProductException;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.ProductRepository;
import com.doj0.validation.ProductValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    
    private final ProductValidator validator;

    private final Clock clock;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProducts(
        FilterProductDto filters
    ) {
        return productRepository.findProducts(filters);
    }

    public Product getProductById(UUID id) {
        return productRepository.findById(id)
            .orElseThrow(() ->
                new ProductNotFoundException()
            );
    }

    public Product createProduct(CreateProductDto dto) {
        validator.validateCreate(dto);

        if (productRepository.existsByName(
            dto.getName()
        )) {
            throw new DuplicateProductException(
                "A product with this name already exits"
            );
        }

        return productRepository.save(
            new Product(
                UUID.randomUUID(), 
                generateSku(dto.getName()), 
                dto.getName(), 
                dto.getDescription(), 
                dto.getPrice(), 
                dto.getStockQuantity(), 
                dto.getActive(), 
                LocalDateTime.now(clock), 
                null
            )
        );
    }

    public Product updateProduct(UUID id, UpdateProductDto dto) {
        Product product = getProductById(id);
        
        validator.validateUpdate(dto);

        if (dto.getName() != null) {

            if (productRepository.existsByName(
                dto.getName()
            )) {
                throw new DuplicateProductException(
                    "A product with this name already exits"
                );
            }

            product.setName(dto.getName());
        }

        if (dto.getDescription() != null) {
            product.setDescription(dto.getDescription());
        }

        if (dto.getPrice() != null) {
            product.setPrice(dto.getPrice());
        }

        if (dto.getStockQuantity() != null) {
            product.setStockQuantity(dto.getStockQuantity());
        }

        if (dto.getActive() != null) {
            product.setActive(dto.getActive());
        }

        product.setUpdatedAt(LocalDateTime.now(clock));

        return productRepository.save(product);
    }

    public void deleteProduct(UUID id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public Product addStock(UUID id, int quantity) {
        Product product = getProductById(id);

        validator.validateUpdateStock(quantity);

        product.setStockQuantity(
            product.getStockQuantity() + quantity
        );

        return productRepository.save(product);
    }

    public Product reduceStock(UUID id, int quantity) {
        Product product = getProductById(id);

        validator.validateUpdateStock(quantity);
        
        int newQty = product.getStockQuantity() - quantity;

        if (newQty < 0) {
            throw new IllegalArgumentException(
                "Insufficent product stock"
            );
        }

        product.setStockQuantity(newQty);

        return productRepository.save(product);
    }

    public Product updateStock(UUID id, int quantity) {
        Product product = getProductById(id);

        validator.validateUpdateStock(quantity);
    
        product.setStockQuantity(quantity);

        return productRepository.save(product);
    }

    // Helpers

    private String generateSku(String productName) {
    return productName
        .trim()
        .toUpperCase()
        .replaceAll("[^A-Z0-9]+", "-")
        .replaceAll("^-|-$", "");
}
}
