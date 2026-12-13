package com.doj0.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

    public List<CartItem> getCartItems(UUID cartId) {
        return cartItemRepository.findCartItems(cartId);
    }

    public List<CartItem> getLatestCartItems(

    ) {
        return cartItemRepository.findCartItems(
            getLatestCart().getId()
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
        
        List<CartItem> latestItems = getLatestCartItems();
        
        Optional<CartItem> existing = latestItems
            .stream()
            .filter(ci -> 
                ci.getProduct().getId().equals(
                    product.getId()
                )
            )
            .findFirst();

        if (existing.isPresent()) {
            CartItem ci = existing.get();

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
    
    public void removeFromCart(UUID productId) {
        Optional<CartItem> existing = getLatestCartItems()
            .stream()
            .filter(ci ->
                ci.getProduct().getId().equals(productId)   
            ) 
            .findFirst();

        if (existing.isEmpty()) {
            throw new IllegalArgumentException(
                "Cart item not found"
            );
        }

        cartItemRepository.delete(
            getLatestCart().getId(), 
            existing.get()
        );
    }

    public void updateCartItemQuantity(UUID productId, int quantity) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> 
                new ProductNotFoundException()
            );
        
        Optional<CartItem> existing = getLatestCartItems()
            .stream()
            .filter(ci ->
                ci.getProduct().getId().equals(productId)   
            ) 
            .findFirst();

        if (existing.isEmpty()) {
            throw new IllegalArgumentException(
                "Cart item not found"
            );
        }

        CartItem ci = existing.get();

        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Insufficient productstock quantity"
            );
        }

        ci.setQuantity(quantity);
        cartItemRepository.save(
            getLatestCart().getId(), 
            ci
        );
    }

}
