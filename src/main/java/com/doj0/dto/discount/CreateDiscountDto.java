package com.doj0.dto.discount;

import java.math.BigDecimal;

import com.doj0.domain.enums.DiscountType;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreateDiscountDto {

    private String name;
    private DiscountType type;
    private BigDecimal value;
    private BigDecimal minimumPurchase;
    private Boolean active;
}
