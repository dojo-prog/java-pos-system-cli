package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.model.Product;
import com.doj0.dto.product.CreateProductDto;
import com.doj0.exception.DuplicateProductException;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.ProductRepository;
import com.doj0.validation.ProductValidator;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-01-01T10:00:00Z"),
        ZoneOffset.UTC
    );
    private static final LocalDateTime NOW =
        LocalDateTime.now(FIXED_CLOCK);

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(
            productRepository,
            new ProductValidator(),
            FIXED_CLOCK
        );
    }

    @Test
    void createProduct_validDto_savesProductWithGeneratedSkuAndTimestamp() {
        CreateProductDto dto = new CreateProductDto(
            "Wireless Mouse",
            "A great wireless mouse for office",
            new BigDecimal("19.99"),
            10,
            true
        );

        when(productRepository.existsByName("Wireless Mouse"))
            .thenReturn(false);
        when(productRepository.save(any(Product.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.createProduct(dto);

        assertNotNull(result.getId());
        assertEquals("WIRELESS-MOUSE", result.getSku());
        assertEquals("Wireless Mouse", result.getName());
        assertEquals(10, result.getStockQuantity());
        assertEquals(NOW, result.getCreatedAt());
        assertNull(result.getUpdatedAt());
        verify(productRepository).save(result);
    }

    @Test
    void createProduct_duplicateName_throwsAndNeverSaves() {
        CreateProductDto dto = new CreateProductDto(
            "Wireless Mouse",
            "A great wireless mouse for office",
            new BigDecimal("19.99"),
            10,
            true
        );

        when(productRepository.existsByName("Wireless Mouse"))
            .thenReturn(true);

        assertThrows(
            DuplicateProductException.class,
            () -> productService.createProduct(dto)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void createProduct_invalidDto_throwsFromValidatorAndNeverSaves() {
        CreateProductDto dto = new CreateProductDto(
            "A",
            null,
            new BigDecimal("10.00"),
            5,
            true
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.createProduct(dto)
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void getProductById_whenMissing_throwsProductNotFoundException() {
        UUID id = UUID.randomUUID();

        when(productRepository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ProductNotFoundException.class,
            () -> productService.getProductById(id)
        );
    }

    @Test
    void reduceStock_whenQuantityExceedsStock_throwsAndNeverSaves() {
        UUID id = UUID.randomUUID();
        Product product = new Product(
            id,
            "SKU-1",
            "Wireless Mouse",
            "A great wireless mouse for office",
            new BigDecimal("19.99"),
            3,
            true,
            NOW,
            null
        );

        when(productRepository.findById(id))
            .thenReturn(Optional.of(product));

        assertThrows(
            IllegalArgumentException.class,
            () -> productService.reduceStock(id, 5)
        );

        verify(productRepository, never()).save(any(Product.class));
    }
}
