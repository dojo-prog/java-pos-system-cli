package com.doj0.domain.enums.sort;

import java.util.Comparator;

import com.doj0.domain.model.Discount;
import com.doj0.sorting.DiscountSorter;

public enum DiscountSortBy {
    NAME(DiscountSorter.BY_NAME), 
    VALUE(DiscountSorter.BY_VALUE), 
    MINIMUM_PURCHASE(DiscountSorter.BY_MINIMUM_PURCHASE); 

    private Comparator<Discount> sorter; 

    DiscountSortBy(
        Comparator<Discount> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Discount> getSorter() {
        return sorter;
    }
}
