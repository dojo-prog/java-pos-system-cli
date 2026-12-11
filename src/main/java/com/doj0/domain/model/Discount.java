package com.doj0.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

import com.doj0.domain.enums.DiscountType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Discount {

    private UUID id;
    private String name;

    private DiscountType type;
    private BigDecimal value;

    private BigDecimal minimumPurchase;

    private boolean active;
}
