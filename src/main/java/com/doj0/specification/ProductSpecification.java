package com.doj0.specification;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Predicate;

import com.doj0.domain.model.Product;

public class ProductSpecification {

    public Predicate<Product> containsKeyword(String search) {
        return p ->
            p.getName().toLowerCase()
                .contains(search.toLowerCase());
    }

    public Predicate<Product> meetsMinPrice(BigDecimal price) {
        return p -> 
            p.getPrice().compareTo(price) >= 0;
    }

    public Predicate<Product> meetsMaxPrice(BigDecimal price) {
        return p -> 
            p.getPrice().compareTo(price) <= 0;
    }

    public Predicate<Product> isOutOfStock() {
        return  p -> p.getStockQuantity() <= 0;
    }

    public Predicate<Product> isLowOnStock() {
        return  p -> 
            p.getStockQuantity() <= 5 &&
            p.getStockQuantity() >= 1;
    }

    public Predicate<Product> isActive() {
        return p -> p.isActive();
    }

    public Predicate<Product> matchesId(UUID id) {
        return p -> p.getId().equals(id);
    }

    public Predicate<Product> matchesName(String name) {
        return p -> p.getName().equalsIgnoreCase(name);
    }
}
