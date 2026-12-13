package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Product;
import com.doj0.exception.ProductNotFoundException;
import com.doj0.repository.CartItemRepository;
import com.doj0.repository.CartRepository;
import com.doj0.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-01-01T10:00:00Z"),
        ZoneOffset.UTC
    );
    private static final LocalDateTime NOW =
        LocalDateTime.now(FIXED_CLOCK);

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ProductRepository productRepository;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(
            cartRepository,
            cartItemRepository,
            productRepository,
            FIXED_CLOCK
        );
    }

    @Test
    void addToCart_newProduct_savesItemBoundToLatestCart() {
        UUID productId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Product product = product(productId, 5);
        Cart cart = cart(cartId);

        when(productRepository.findById(productId))
            .thenReturn(Optional.of(product));
        when(cartRepository.findLatestCart())
            .thenReturn(Optional.of(cart));
        when(cartItemRepository.findCartItems(cartId))
            .thenReturn(new HashMap<>());
        when(cartItemRepository.save(eq(cartId), any(CartItem.class)))
            .thenAnswer(invocation -> invocation.getArgument(1));

        CartItem result = cartService.addToCart(productId, 2);

        assertEquals(2, result.getQuantity());
        assertSame(product, result.getProduct());
        assertSame(cart, result.getCart());
        verify(cartItemRepository).save(eq(cartId), eq(result));
    }

    @Test
    void addToCart_existingProduct_incrementsQuantityAndSaves() {
        UUID productId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Product product = product(productId, 10);
        Cart cart = cart(cartId);
        CartItem existing = new CartItem(cart, product, 2);

        Map<UUID, CartItem> items = new HashMap<>();
        items.put(productId, existing);

        when(productRepository.findById(productId))
            .thenReturn(Optional.of(product));
        when(cartRepository.findLatestCart())
            .thenReturn(Optional.of(cart));
        when(cartItemRepository.findCartItems(cartId))
            .thenReturn(items);
        when(cartItemRepository.save(eq(cartId), any(CartItem.class)))
            .thenAnswer(invocation -> invocation.getArgument(1));

        CartItem result = cartService.addToCart(productId, 3);

        assertEquals(5, result.getQuantity());
        assertSame(existing, result);
        verify(cartItemRepository).save(cartId, existing);
    }

    @Test
    void addToCart_exceedsAvailableStock_throwsAndNeverSaves() {
        UUID productId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Product product = product(productId, 3);
        Cart cart = cart(cartId);
        CartItem existing = new CartItem(cart, product, 2);

        Map<UUID, CartItem> items = new HashMap<>();
        items.put(productId, existing);

        when(productRepository.findById(productId))
            .thenReturn(Optional.of(product));
        when(cartRepository.findLatestCart())
            .thenReturn(Optional.of(cart));
        when(cartItemRepository.findCartItems(cartId))
            .thenReturn(items);

        assertThrows(
            IllegalArgumentException.class,
            () -> cartService.addToCart(productId, 2)
        );

        verify(cartItemRepository, never())
            .save(any(UUID.class), any(CartItem.class));
    }

    @Test
    void addToCart_nonPositiveQuantity_throwsWithoutTouchingRepositories() {
        assertThrows(
            IllegalArgumentException.class,
            () -> cartService.addToCart(UUID.randomUUID(), 0)
        );

        verifyNoInteractions(
            productRepository,
            cartRepository,
            cartItemRepository
        );
    }

    @Test
    void addToCart_unknownProduct_throwsProductNotFoundException() {
        UUID productId = UUID.randomUUID();

        when(productRepository.findById(productId))
            .thenReturn(Optional.empty());

        assertThrows(
            ProductNotFoundException.class,
            () -> cartService.addToCart(productId, 1)
        );

        verifyNoInteractions(cartRepository, cartItemRepository);
    }

    @Test
    void removeFromCart_missingItem_throwsAndNeverDeletes() {
        UUID productId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Cart cart = cart(cartId);

        when(cartRepository.findLatestCart())
            .thenReturn(Optional.of(cart));
        when(cartItemRepository.findCartItems(cartId))
            .thenReturn(new HashMap<>());

        assertThrows(
            IllegalArgumentException.class,
            () -> cartService.removeFromCart(productId)
        );

        verify(cartItemRepository, never())
            .delete(any(UUID.class), any(CartItem.class));
    }

    @Test
    void getLatestCart_whenNoneExists_createsAndSavesCart() {
        when(cartRepository.findLatestCart())
            .thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(cartItemRepository.findCartItems(any(UUID.class)))
            .thenReturn(new HashMap<>());

        Cart result = cartService.getLatestCart();

        assertNotNull(result.getId());
        assertNotNull(result.getItems());
        assertEquals(0, result.getItems().size());
        verify(cartRepository).save(any(Cart.class));
    }

    private Product product(UUID id, int stockQuantity) {
        return new Product(
            id,
            "SKU-1",
            "Wireless Mouse",
            "A great wireless mouse for office",
            new BigDecimal("10.00"),
            stockQuantity,
            true,
            NOW,
            null
        );
    }

    private Cart cart(UUID id) {
        return new Cart(id, new HashMap<>(), NOW, null, false);
    }
}
