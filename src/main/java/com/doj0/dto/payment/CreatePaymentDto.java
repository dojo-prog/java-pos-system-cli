package com.doj0.dto.payment;

import java.math.BigDecimal;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreatePaymentDto {

    private PaymentMethod method;
    private PaymentStatus status;

    private BigDecimal amountTendered;
    private BigDecimal amountDue;
    private BigDecimal changeAmount;
}
