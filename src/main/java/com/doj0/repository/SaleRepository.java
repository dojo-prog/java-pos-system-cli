package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Sale;

public interface SaleRepository {

    Map<UUID, Sale> loadSales();

    List<Sale> findAllSales();

    Optional<Sale> findSaleById(UUID id); 
}
