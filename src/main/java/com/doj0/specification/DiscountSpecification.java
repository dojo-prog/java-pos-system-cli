package com.doj0.specification;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Predicate;

import com.doj0.domain.enums.DiscountType;
import com.doj0.domain.model.Discount;

public class DiscountSpecification {

    public Predicate<Discount> containsKeyword(String search) {
        return d -> 
            d.getName().toLowerCase()
                .contains(search.toLowerCase());
    }

    public Predicate<Discount> belongsToType(DiscountType type) {
        return d -> d.getType() == type;
    }

    public Predicate<Discount> meetsMinValue(BigDecimal value) {
        return d -> d.getValue().compareTo(value) >= 0;
    }

    public Predicate<Discount> meetsMaxValue(BigDecimal value) {
        return d -> d.getValue().compareTo(value) <= 0;
    }

    public Predicate<Discount> isActive() {
        return d -> d.isActive();
    }

    public Predicate<Discount> matchesId(UUID id) {
        return d -> d.getId().equals(id);
    }
    
    public Predicate<Discount> matchesName(String name) {
        return d -> d.getName().equalsIgnoreCase(name);
    }
}
