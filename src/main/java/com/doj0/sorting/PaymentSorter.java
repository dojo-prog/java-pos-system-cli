package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Payment;

public class PaymentSorter {

    public static final Comparator<Payment> BY_PAID_AT 
        = Comparator.comparing(
            Payment::getPaidAt,
            Comparator.nullsLast(Comparator.naturalOrder())
        );

    public static final Comparator<Payment> BY_AMOUNT_DUE 
        = Comparator.comparing(
            Payment::getAmountDue,
            Comparator.nullsLast(Comparator.naturalOrder())
        );
}
