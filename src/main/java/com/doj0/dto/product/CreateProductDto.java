package com.doj0.dto.product;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreateProductDto {

    private String name; 
    private String description; 
    private BigDecimal price; 
    private Integer stockQuantity; 
    private Boolean active; 
}
