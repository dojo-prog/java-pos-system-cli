package com.doj0.domain.enums.sort;

import java.util.Comparator;

import com.doj0.domain.model.Sale;
import com.doj0.sorting.SaleSorter;

public enum SaleSortBy {
    COMPLETED_AT(SaleSorter.BY_COMPLETED_AT),
    TOTAL_AMOUNT(SaleSorter.BY_TOTAL_AMOUNT);

    private Comparator<Sale> sorter; 

    SaleSortBy(
        Comparator<Sale> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Sale> getSorter() {
        return sorter;
    }
}
