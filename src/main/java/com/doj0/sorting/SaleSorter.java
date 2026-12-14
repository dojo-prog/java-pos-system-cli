package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Sale;

public class SaleSorter {

    public static final Comparator<Sale> BY_COMPLETED_AT 
        = Comparator.comparing(
            Sale::getCompletedAt,
            Comparator.nullsLast(Comparator.naturalOrder())
        );

    public static final Comparator<Sale> BY_TOTAL_AMOUNT 
        = Comparator.comparing(Sale::getTotalAmount);
}
