package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.CartItem;

public interface CartItemRepository {

    Map<UUID, List<CartItem>> loadCartItems();

    List<CartItem> findCartItems(UUID cartId); 
}
