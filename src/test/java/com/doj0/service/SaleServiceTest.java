package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;
import com.doj0.exception.SaleNotFoundException;
import com.doj0.repository.SaleItemRepository;
import com.doj0.repository.SaleRepository;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;
    @Mock
    private SaleItemRepository saleItemRepository;

    private SaleService saleService;

    @BeforeEach
    void setUp() {
        saleService = new SaleService(
            saleRepository,
            saleItemRepository
        );
    }

    @Test
    void getSaleById_whenMissing_throwsSaleNotFoundException() {
        UUID id = UUID.randomUUID();

        when(saleRepository.findSaleById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            SaleNotFoundException.class,
            () -> saleService.getSaleById(id)
        );
    }

    @Test
    void getSaleById_whenFound_attachesItemsFromRepository() {
        UUID id = UUID.randomUUID();
        Sale sale = sale(id);
        List<SaleItem> items = new ArrayList<>();

        when(saleRepository.findSaleById(id))
            .thenReturn(Optional.of(sale));
        when(saleItemRepository.findSaleItems(id))
            .thenReturn(items);

        Sale result = saleService.getSaleById(id);

        assertSame(sale, result);
        assertSame(items, result.getItems());
        verify(saleItemRepository).findSaleItems(id);
    }

    @Test
    void saveSaleItems_passesSaleIdThroughToRepository() {
        UUID saleId = UUID.randomUUID();
        List<SaleItem> items = new ArrayList<>();

        when(saleItemRepository.saveItems(saleId, items))
            .thenReturn(items);

        List<SaleItem> result = saleService.saveSaleItems(
            saleId,
            items
        );

        assertSame(items, result);
        assertTrue(result.isEmpty());
        verify(saleItemRepository).saveItems(saleId, items);
    }

    private Sale sale(UUID id) {
        return new Sale(
            id,
            null,
            null,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            null,
            null,
            null
        );
    }
}
