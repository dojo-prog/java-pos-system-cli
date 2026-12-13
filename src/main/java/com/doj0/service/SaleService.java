package com.doj0.service;

import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;
import com.doj0.dto.sale.FilterSaleDto;
import com.doj0.exception.SaleNotFoundException;
import com.doj0.repository.SaleItemRepository;
import com.doj0.repository.SaleRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;

    public List<Sale> getAllSales() {
        return saleRepository.findAllSales();
    }

    public List<Sale> getSales(FilterSaleDto filters) {
        return saleRepository.findSales(filters);
    }

    public Sale saveSale(Sale sale) {
        return saleRepository.save(sale);
    }

    public Sale getSaleById(UUID id) {
        Sale sale = saleRepository.findSaleById(id)
            .orElseThrow(() ->
                new SaleNotFoundException()
            );

        sale.setItems(getSaleItems(id));

        return sale;
    } 

    public List<SaleItem> getSaleItems(UUID saleId) {
        return saleItemRepository.findSaleItems(saleId);
    }

    public List<SaleItem> saveSaleItems(
        UUID saleId, 
        List<SaleItem> saleItems
    ) {
        return saleItemRepository.saveItems(saleId, saleItems);
    }
}
