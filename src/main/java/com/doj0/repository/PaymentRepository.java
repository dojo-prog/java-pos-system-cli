package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Payment;
import com.doj0.dto.payment.FilterPaymentDto;

public interface PaymentRepository 
    extends Repository<UUID, Payment> {

    Map<UUID, Payment> loadPayments(); 

    List<Payment> findPayments(FilterPaymentDto filters);
}
