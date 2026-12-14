package com.doj0.mapper.file;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Sale;

public class SaleFileMapper extends FileMapper {

    public Sale toSale(
        String csvRow,
        Map<UUID, Payment> payments
    ) {
        
        String[] cols = returnColumns(
            csvRow, 
            "Sale",
            8
        );

        try {
            UUID id = UUID.fromString(cols[0]);
            String receiptNumber = cols[1];
            BigDecimal subtotal = new BigDecimal(cols[2]);
            BigDecimal discountAmount = new BigDecimal(cols[3]);
            BigDecimal totalAmount = new BigDecimal(cols[4]);
            UUID paymentId = UUID.fromString(cols[5]);
            SaleStatus status = SaleStatus.valueOf(cols[6]);
            LocalDateTime completedAt = cols[7].isBlank()
                ? null
                : LocalDateTime.parse(cols[7]);

            return new Sale(
                id, 
                receiptNumber, 
                null, 
                subtotal, 
                discountAmount, 
                totalAmount, 
                payments.get(paymentId), 
                status, 
                completedAt
            );


        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid sale csv data",
                e
            );
        }
    }

    public String toCsvRow(Sale sale) {

        return String.join(",", 
            resolveColValue(sale.getId()),
            resolveColValue(sale.getReceiptNumber()),
            resolveColValue(sale.getSubtotal()),
            resolveColValue(sale.getDiscountAmount()),
            resolveColValue(sale.getTotalAmount()),
            resolveColValue(sale.getPayment().getId()),
            resolveColValue(sale.getStatus()),
            resolveColValue(sale.getCompletedAt())
        );
    }
}
