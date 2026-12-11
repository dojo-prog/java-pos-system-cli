package com.doj0.dto.payment;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FilterPayementDto {

    private PaymentMethod method;
    private PaymentStatus status;
}
