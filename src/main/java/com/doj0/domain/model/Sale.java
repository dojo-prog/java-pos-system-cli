package com.doj0.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.enums.SaleStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Sale {

    private UUID id;
    private String receiptNumber;

    private List<SaleItem> items;

    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;

    private Payment payment;

    private SaleStatus status;

    private LocalDateTime completedAt;
}
