package com.doj0.mapper.file;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import com.doj0.domain.model.Cart;

public class CartFileMapper extends FileMapper {

    public Cart toCart(String csvRow) {
        
        String[] cols = returnColumns(
            csvRow, 
            "Cart",
            4
        );

        try {
            UUID id = UUID.fromString(cols[0]);
            LocalDateTime createdAt = LocalDateTime.parse(cols[1]);
            LocalDateTime updatedAt = cols[2].isBlank()
                ? null
                : LocalDateTime.parse(cols[2]);
            boolean checkedOut = Boolean.parseBoolean(cols[3]);

            return new Cart(
                id, 
                null, 
                createdAt, 
                updatedAt, 
                checkedOut
            );

        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid cart csv row data"
            );
        }
    }

    public String toCsvRow(Cart cart) {

        return String.join(",", 
            resolveColValue(cart.getId()),
            resolveColValue(cart.getCreatedAt()),
            resolveColValue(cart.getUpdatedAt()),
            resolveColValue(cart.isCheckedOut())
        );
    }
}
