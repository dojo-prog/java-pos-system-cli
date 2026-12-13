package com.doj0.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Cart;

public interface CartRepository {

    Map<UUID, Cart> loadCarts();

    List<Cart> findAllCarts();

    Optional<Cart> findLatestCart();

    Cart save(Cart cart);

    Optional<Cart> findById(UUID id);
}
