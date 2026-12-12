package com.doj0.mapper.file;

import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import com.doj0.domain.enums.DiscountType;
import com.doj0.domain.model.Discount;

public class DiscountFileMapper extends FileMapper {

    public Discount toDiscount(String csvRow) {
        
        String[] cols = returnColumns(
            csvRow, 
            "Discount",
            6
        );

        try {
            UUID id = UUID.fromString(cols[0]);
            String name = cols[1];
            DiscountType type = DiscountType.valueOf(cols[2]);
            BigDecimal value = new BigDecimal(cols[3]);
            BigDecimal minimumPurchase = new BigDecimal(cols[4]);
            boolean active = Boolean.parseBoolean(cols[5]);

            return new Discount(
                id, 
                name, 
                type, 
                value, 
                minimumPurchase, 
                active
            );

        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid discount csv data", 
                e
            );
        }
    }

    public String toCsvRow(Discount discount) {
        
        return String.join(",", 
            resolveColValue(discount.getId()),
            resolveColValue(discount.getName()),
            resolveColValue(discount.getType()),
            resolveColValue(discount.getValue()),
            resolveColValue(discount.getMinimumPurchase()),
            resolveColValue(discount.isActive())
        );
    }
}
