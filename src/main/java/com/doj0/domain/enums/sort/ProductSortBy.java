package com.doj0.domain.enums.sort;

import java.util.Comparator;

import com.doj0.domain.model.Product;
import com.doj0.sorting.ProductSorter;

public enum ProductSortBy {
    CREATED_AT(ProductSorter.BY_CREATED_AT),
    NAME(ProductSorter.BY_NAME), 
    PRICE(ProductSorter.BY_PRICE), 
    STOCK_QUANTITY(ProductSorter.BY_STOCK);

    private Comparator<Product> sorter; 

    ProductSortBy(
        Comparator<Product> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Product> getSorter() {
        return sorter;
    }
}
