package com.doj0.specification;

import java.util.function.Predicate;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;
import com.doj0.domain.model.Payment;

public class PaymentSpecification {

    public Predicate<Payment> belongsToMethod(
        PaymentMethod method
    ) {
        return p -> p.getMethod() == method;
    }

    public Predicate<Payment> belongsToStatus(
        PaymentStatus status
    ) {
        return p -> p.getStatus() == status;
    }
}
