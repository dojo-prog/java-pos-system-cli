package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.CartItem;

public interface CartItemRepository {

    Map<UUID, List<CartItem>> loadCartItems();

    Map<UUID, CartItem> findCartItems(UUID cartId); 

    Optional<CartItem> findByCartAndProduct(
        UUID cartId, 
        UUID productId
    );

    CartItem save(UUID cartId, CartItem ci);

    void delete(UUID cartId, CartItem ci); 
}
