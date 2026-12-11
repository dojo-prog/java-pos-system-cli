package com.doj0.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Payment {

    private UUID id;

    private PaymentMethod method;
    private PaymentStatus status;

    private BigDecimal amountTendered;
    private BigDecimal amountDue;
    private BigDecimal changeAmount;

    private LocalDateTime paidAt;
}