package com.doj0.sorting;

import java.util.Comparator;

import com.doj0.domain.model.Discount;


public class DiscountSorter {

    public static final Comparator<Discount> BY_NAME 
        = Comparator.comparing(Discount::getName); 
    
    public static final Comparator<Discount> BY_VALUE 
        = Comparator.comparing(Discount::getValue);

    public static final Comparator<Discount> BY_MINIMUM_PURCHASE 
        = Comparator.comparing(Discount::getMinimumPurchase);
}
