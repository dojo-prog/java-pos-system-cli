package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Product;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.CartItemRepository;
import com.doj0.repository.CartRepository;
import com.doj0.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    private final Clock clock;

    public List<Cart> getAllCarts() {
        return cartRepository.findAllCarts();
    }

    public Cart getLatestCart() {
        Cart cart = resolveLatestCart();

        cart.setItems(
            cartItemRepository.findCartItems(cart.getId())
        );

        return cart;
    }

    public Map<UUID, CartItem> getCartItems(UUID cartId) {
        return cartItemRepository.findCartItems(cartId);
    }

    public Map<UUID, CartItem> getLatestCartItems() {
        return cartItemRepository.findCartItems(
            resolveLatestCart().getId()
        );
    }

    private Cart resolveLatestCart() {
        return cartRepository.findLatestCart().orElseGet(() ->
            cartRepository.save(
                new Cart(
                    UUID.randomUUID(),
                    null,
                    LocalDateTime.now(clock),
                    null,
                    false
                )
            )
        );
    }

    public CartItem addToCart(UUID productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero"
            );
        }

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );

        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Insufficient stock quantity"
            );
        }
        
        Map<UUID, CartItem> latestItems = getLatestCartItems();
        
        CartItem ci = latestItems.get(product.getId());

        if (ci != null) {
            int newQty = ci.getQuantity() + quantity;

            if (newQty > product.getStockQuantity()) {
                throw new IllegalArgumentException(
                    "Insufficient stock quantity"
                );
            }

            ci.setQuantity(newQty);
            return cartItemRepository.save(
                ci.getCart().getId(), 
                ci
            );
        }

        CartItem newItem = new CartItem(
            getLatestCart(), 
            product, 
            quantity
        );

        return cartItemRepository.save(
            newItem.getCart().getId(), 
            newItem
        );
    }
    
    public void checkoutCart(Cart cart) {
        cart.setCheckedOut(true);
        cart.setUpdatedAt(LocalDateTime.now(clock));
        cartRepository.save(cart);

        if (cart.getItems() != null) {
            for (CartItem ci : cart.getItems().values()) {
                cartItemRepository.delete(cart.getId(), ci);
            }
        }
    }

    public void removeFromCart(UUID productId) {
        CartItem ci = getLatestCartItems()
            .get(productId);

        if (ci == null) {
            throw new IllegalArgumentException(
                "Cart item not found"
            );
        }

        cartItemRepository.delete(
            getLatestCart().getId(), 
            ci
        );
    }

    public void updateCartItemQuantity(UUID productId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero"
            );
        }

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
        
        CartItem ci = getLatestCartItems()
            .get(productId);

        if (ci == null) {
            throw new IllegalArgumentException(
                "Cart item not found"
            );
        }

        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Insufficient product stock quantity"
            );
        }

        ci.setQuantity(quantity);
        cartItemRepository.save(
            getLatestCart().getId(), 
            ci
        );
    }

}
