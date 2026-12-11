package com.doj0.dto.product;

import java.math.BigDecimal;

import com.doj0.domain.enums.sort.ProductSortBy;
import com.doj0.domain.enums.sort.SortOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterProductDto {

    private String search; 
    private BigDecimal minPrice;
    private BigDecimal maxPrice; 
    private Boolean outOfStock;  
    private Boolean lowStock;  
    private Boolean isActive;
    
    private ProductSortBy sortBy; 
    private SortOrder sortOrder;
}
