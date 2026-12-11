package com.doj0.dto.sale;

import com.doj0.domain.enums.SaleStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterSaleDto {

    private SaleStatus status;
}
