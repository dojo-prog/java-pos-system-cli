package com.doj0.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SaleItem {

    private final Sale sale;

    private final UUID productId;
    private final String sku;
    private final String productName;

    private final BigDecimal unitPrice;
    private final int quantity;
    private final BigDecimal lineTotal;
}