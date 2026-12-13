package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Sale;
import com.doj0.dto.sale.FilterSaleDto;

public interface SaleRepository {

    Map<UUID, Sale> loadSales();

    List<Sale> findAllSales();

    List<Sale> findSales(FilterSaleDto filters);

    Sale save(Sale sale);

    Optional<Sale> findSaleById(UUID id); 
}
