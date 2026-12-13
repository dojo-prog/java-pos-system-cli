package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Payment;
import com.doj0.dto.payment.CreatePaymentDto;
import com.doj0.dto.payment.FilterPaymentDto;
import com.doj0.dto.payment.UpdatePaymentDto;
import com.doj0.exception.PaymentNotFoundException;
import com.doj0.repository.PaymentRepository;
import com.doj0.validation.PaymentValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    
    private final PaymentValidator validator;

    private final Clock clock;
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPayments(FilterPaymentDto filters) {
        return paymentRepository.findPayments(filters);
    }

    public Payment getPaymentById(UUID id) {
        return paymentRepository.findById(id)
            .orElseThrow(() -> 
                new PaymentNotFoundException()
            );
    }

    public Payment createPayment(CreatePaymentDto dto) {
        return paymentRepository.save(
            new Payment(
                UUID.randomUUID(), 
                dto.getMethod(), 
                dto.getStatus(), 
                dto.getAmountTendered(), 
                dto.getAmountDue(), 
                dto.getChangeAmount(), 
                LocalDateTime.now(clock)
            )
        );
    }

    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    public Payment updatePayment(UUID id, UpdatePaymentDto dto) {
        Payment payment = getPaymentById(id);

        validator.validateUpdate(dto);

        if (dto.getMethod() != null) {
            payment.setMethod(dto.getMethod());
        }

        if (dto.getStatus() != null) {
            validator.validateStatusTransition(
                payment.getStatus(), 
                dto.getStatus()
            );

            payment.setStatus(dto.getStatus());
        }

        return paymentRepository.save(payment);
    }

}
