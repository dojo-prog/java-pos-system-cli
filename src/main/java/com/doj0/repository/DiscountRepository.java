package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Discount;
import com.doj0.dto.discount.FilterDiscountDto;

public interface DiscountRepository
    extends Repository<UUID, Discount> {

    Map<UUID, Discount> loadDiscounts();
    List<Discount> findDiscounts(FilterDiscountDto filters);
    
    boolean existsByName(String name);
}
