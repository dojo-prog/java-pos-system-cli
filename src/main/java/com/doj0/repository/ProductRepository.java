package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Product;
import com.doj0.dto.product.FilterProductDto;

public interface ProductRepository 
    extends Repository<UUID, Product> {

    Map<UUID, Product> loadProducts();
    List<Product> findProducts(FilterProductDto filters);

    boolean existsByName(String name);
}
