package com.doj0.mapper.file;

import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Product;

public class CartItemFileMapper extends FileMapper {

    public CartItem toCartItem(
        String csvRow,
        Map<UUID, Cart> carts, 
        Map<UUID, Product> products
    ) {

        String[] cols = returnColumns(
            csvRow, 
            "Cart item",
            3
        );

        try {
            UUID cartId = UUID.fromString(cols[0]); 
            UUID productId = UUID.fromString(cols[1]);
            int quantity = Integer.parseInt(cols[2]);
            
            return new CartItem(
                carts.get(cartId), 
                products.get(productId), 
                quantity
            );

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid cart csv row data"
            );
        }
    }

    public String toCsvRow(CartItem ci) {

        return String.join(",", 
            resolveColValue(ci.getCart().getId()),  
            resolveColValue(ci.getProduct().getId()),
            resolveColValue(ci.getQuantity())  
        );
    }
}
