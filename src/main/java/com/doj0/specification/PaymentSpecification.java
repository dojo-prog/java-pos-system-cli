package com.doj0.specification;

import java.util.UUID;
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

    public Predicate<Payment> matchesId(UUID id) {
        return p -> p.getId().equals(id);
    }
}
