package com.doj0.dto.discount;

import java.math.BigDecimal;

import com.doj0.domain.enums.DiscountType;
import com.doj0.domain.enums.sort.DiscountSortBy;
import com.doj0.domain.enums.sort.SortOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterDiscountDto {
    
    private String search; 
    private DiscountType type; 
    private BigDecimal minValue; 
    private BigDecimal maxValue;
    private Boolean isActive; 

    private DiscountSortBy sortBy;
    private SortOrder sortOrder;
}
