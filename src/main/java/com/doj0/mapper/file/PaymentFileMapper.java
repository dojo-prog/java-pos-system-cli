package com.doj0.mapper.file;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;
import com.doj0.domain.model.Payment;

public class PaymentFileMapper extends FileMapper {

    public Payment toPayment(String csvRow) {

        String[] cols = returnColumns(
            csvRow, 
            "Payment", 
            7
        );

        try {
            UUID id = UUID.fromString(cols[0]);
            PaymentMethod method = PaymentMethod.valueOf(cols[1]);
            PaymentStatus status = PaymentStatus.valueOf(cols[2]);
            BigDecimal amountTendered = cols[3].isBlank()
                ? null
                : new BigDecimal(cols[3]);
            BigDecimal amountDue = cols[4].isBlank()
                ? null
                : new BigDecimal(cols[4]);
            BigDecimal changeAmount = cols[5].isBlank()
                ? null
                : new BigDecimal(cols[5]);
            LocalDateTime paidAt = cols[6].isBlank()
                ? null
                : LocalDateTime.parse(cols[6]);

            return new Payment(
                id, 
                method, 
                status, 
                amountTendered, 
                amountDue, 
                changeAmount, 
                paidAt
            );

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid payment row data"
            );
        }
    }

    public String toCsvRow(Payment payment) {

        return String.join(",", 
            resolveColValue(payment.getId()),
            resolveColValue(payment.getMethod()),
            resolveColValue(payment.getStatus()),
            resolveColValue(payment.getAmountTendered()),
            resolveColValue(payment.getAmountDue()),
            resolveColValue(payment.getChangeAmount()),
            resolveColValue(payment.getPaidAt())
        );
    }
}
