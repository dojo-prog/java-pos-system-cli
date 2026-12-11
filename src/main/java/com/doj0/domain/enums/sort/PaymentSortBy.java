package com.doj0.domain.enums.sort;

import java.util.Comparator;

import com.doj0.domain.model.Payment;
import com.doj0.sorting.PaymentSorter;

public enum PaymentSortBy {
    PAID_AT(PaymentSorter.BY_PAID_AT),
    AMOUNT_DUE(PaymentSorter.BY_AMOUNT_DUE);

    private Comparator<Payment> sorter; 

    PaymentSortBy(
        Comparator<Payment> sorter
    ) {
        this.sorter = sorter;
    }

    public Comparator<Payment> getSorter() {
        return sorter;
    }
}
