package com.doj0.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Product {

    private UUID id;
    private String sku;
    private String name;
    private String description;

    private BigDecimal price;
    private int stockQuantity;

    private boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
