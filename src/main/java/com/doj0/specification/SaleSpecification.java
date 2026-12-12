package com.doj0.specification;

import java.util.function.Predicate;

import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.model.Sale;

public class SaleSpecification {

    public Predicate<Sale> belongsToStatus(
        SaleStatus status
    ) {
        return s -> s.getStatus() == status;
    }
}
