package com.doj0.dto.sale;

import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.enums.sort.SaleSortBy;
import com.doj0.domain.enums.sort.SortOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterSaleDto {

    private SaleStatus status;
    
    private SaleSortBy sortBy;
    private SortOrder sortOrder;
}
