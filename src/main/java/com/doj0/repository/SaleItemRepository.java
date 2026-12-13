package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.SaleItem;

public interface SaleItemRepository {

    Map<UUID, List<SaleItem>> loadSaleItems();

    List<SaleItem> findSaleItems(UUID saleId);

    SaleItem save(UUID saleId, SaleItem si);

    List<SaleItem> saveItems(UUID saleId, List<SaleItem> saleItems);
}
