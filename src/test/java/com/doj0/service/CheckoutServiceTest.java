package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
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
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;
import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Product;
import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-01-01T10:00:00Z"),
        ZoneOffset.UTC
    );
    private static final LocalDateTime NOW =
        LocalDateTime.now(FIXED_CLOCK);

    @Mock
    private ProductService productService;
    @Mock
    private CartService cartService;
    @Mock
    private SaleService saleService;
    @Mock
    private PaymentService paymentService;

    private CheckoutService checkoutService;

    @BeforeEach
    void setUp() {
        checkoutService = new CheckoutService(
            productService,
            cartService,
            saleService,
            paymentService,
            FIXED_CLOCK
        );
    }

    @Test
    void checkout_emptyCart_throwsWithoutPersistingAnything() {
        Cart cart = new Cart(
            UUID.randomUUID(),
            new HashMap<>(),
            NOW,
            null,
            false
        );

        when(cartService.getLatestCart()).thenReturn(cart);

        assertThrows(
            IllegalArgumentException.class,
            () -> checkoutService.checkout()
        );

        verifyNoInteractions(
            productService,
            saleService,
            paymentService
        );
    }

    @Test
    void checkout_validCart_calculatesTotalsReducesStockAndPersists() {
        Product mouse = product(
            UUID.randomUUID(),
            "Mouse",
            new BigDecimal("10.00")
        );
        Product keyboard = product(
            UUID.randomUUID(),
            "Keyboard",
            new BigDecimal("5.00")
        );

        Map<UUID, CartItem> items = new HashMap<>();
        items.put(
            mouse.getId(),
            new CartItem(cartWithItems(items), mouse, 2)
        );
        items.put(
            keyboard.getId(),
            new CartItem(cartWithItems(items), keyboard, 3)
        );

        Cart cart = new Cart(
            UUID.randomUUID(),
            items,
            NOW,
            null,
            false
        );

        when(cartService.getLatestCart()).thenReturn(cart);
        when(productService.getProductById(mouse.getId()))
            .thenReturn(mouse);
        when(productService.getProductById(keyboard.getId()))
            .thenReturn(keyboard);
        when(saleService.saveSale(any(Sale.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Sale result = checkoutService.checkout();

        assertEquals(0, result.getSubtotal().compareTo(
            new BigDecimal("35.00")
        ));
        assertEquals(0, result.getTotalAmount().compareTo(
            new BigDecimal("35.00")
        ));

        verify(productService).reduceStock(mouse.getId(), 2);
        verify(productService).reduceStock(keyboard.getId(), 3);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<java.util.List<SaleItem>> itemsCaptor =
            ArgumentCaptor.forClass(java.util.List.class);
        verify(saleService).saveSaleItems(
            eq(result.getId()),
            itemsCaptor.capture()
        );
        assertEquals(2, itemsCaptor.getValue().size());

        verify(saleService).saveSale(result);
        verify(paymentService).savePayment(any(Payment.class));
    }

    @Test
    void pay_alreadyCompletedSale_throwsAndPersistsNothing() {
        Sale sale = sale(
            UUID.randomUUID(),
            new BigDecimal("50.00"),
            SaleStatus.COMPLETED
        );

        when(saleService.getSaleById(sale.getId()))
            .thenReturn(sale);

        assertThrows(
            IllegalStateException.class,
            () -> checkoutService.pay(
                sale.getId(),
                new BigDecimal("60.00")
            )
        );

        verify(paymentService, never()).savePayment(any(Payment.class));
        verify(saleService, never()).saveSale(any(Sale.class));
    }

    @Test
    void pay_amountBelowTotal_throwsAndPersistsNothing() {
        Sale sale = sale(
            UUID.randomUUID(),
            new BigDecimal("50.00"),
            SaleStatus.PENDING
        );

        when(saleService.getSaleById(sale.getId()))
            .thenReturn(sale);

        assertThrows(
            IllegalArgumentException.class,
            () -> checkoutService.pay(
                sale.getId(),
                new BigDecimal("40.00")
            )
        );

        verify(paymentService, never()).savePayment(any(Payment.class));
        verify(saleService, never()).saveSale(any(Sale.class));
    }

    @Test
    void pay_validAmount_completesSaleWithChange() {
        UUID saleId = UUID.randomUUID();
        Sale sale = sale(
            saleId,
            new BigDecimal("50.00"),
            SaleStatus.PENDING
        );

        when(saleService.getSaleById(saleId)).thenReturn(sale);

        Payment result = checkoutService.pay(
            saleId,
            new BigDecimal("60.00")
        );

        assertEquals(0, result.getChangeAmount().compareTo(
            new BigDecimal("10.00")
        ));
        assertEquals(PaymentStatus.COMPLETED, result.getStatus());
        assertEquals(NOW, result.getPaidAt());
        assertEquals(SaleStatus.COMPLETED, sale.getStatus());
        assertEquals(NOW, sale.getCompletedAt());

        verify(paymentService).savePayment(result);
        verify(saleService).saveSale(sale);
    }

    private Sale sale(
        UUID id,
        BigDecimal totalAmount,
        SaleStatus status
    ) {
        Payment payment = new Payment(
            UUID.randomUUID(),
            PaymentMethod.CASH,
            PaymentStatus.PENDING,
            null,
            totalAmount,
            null,
            null
        );

        return new Sale(
            id,
            null,
            null,
            totalAmount,
            BigDecimal.ZERO,
            totalAmount,
            payment,
            status,
            null
        );
    }

    private Product product(
        UUID id,
        String name,
        BigDecimal price
    ) {
        return new Product(
            id,
            name.toUpperCase(),
            name,
            "A valid product description",
            price,
            100,
            true,
            NOW,
            null
        );
    }

    private Cart cartWithItems(Map<UUID, CartItem> items) {
        return new Cart(
            UUID.randomUUID(),
            items,
            NOW,
            null,
            false
        );
    }
}
