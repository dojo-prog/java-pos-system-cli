package com.doj0.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;
import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Product;
import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CheckoutService {

    private final ProductService productService;
    private final CartService cartService;
    private final SaleService saleService;
    private final PaymentService paymentService;

    private final Clock clock;

    public Sale checkout() {
        Sale sale = new Sale(
            UUID.randomUUID(), 
            null, 
            null, 
            null, 
            BigDecimal.ZERO, 
            null, 
            new Payment(
                UUID.randomUUID(), 
                PaymentMethod.CASH, 
                PaymentStatus.PENDING, 
                null, 
                null, 
                null, 
                null
            ), 
            SaleStatus.PENDING, 
            null
        );
        List<SaleItem> saleItems = new ArrayList<>();

        // Fetch cart details
        Cart cart = cartService.getLatestCart();
        Map<UUID, CartItem> cartItems = cart.getItems();

        if (cartItems.size() == 0) {
            throw new IllegalArgumentException(
                "Cart is currently empty"
            );
        }

        // Calculations
        BigDecimal subtotal = cartItems.values()
            .stream()
            .map(ci ->
                ci.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(ci.getQuantity()))   
            )
            .reduce(
                BigDecimal.ZERO,
                (a, b) -> a.add(b)
            );

        BigDecimal total = subtotal;

        sale.setSubtotal(subtotal);
        sale.setTotalAmount(total);
        sale.getPayment().setAmountDue(total);
        
        // Stock Reductions
        for (CartItem ci : cartItems.values()) {
            Product p = productService.getProductById(
                ci.getProduct().getId()
            );

            saleItems.add(
                new SaleItem(
                    sale, 
                    p.getId(), 
                    p.getSku(), 
                    p.getName(), 
                    p.getPrice(), 
                    ci.getQuantity(), 
                    p.getPrice().multiply(
                        BigDecimal.valueOf(
                            ci.getQuantity()
                        ))
                )
            );

            productService.reduceStock(
                p.getId(), 
                ci.getQuantity()
            );
        }

        Sale savedSale = saleService.saveSale(sale);
        saleService.saveSaleItems(savedSale.getId(), saleItems);
        paymentService.savePayment(sale.getPayment());

        cartService.checkoutCart(cart);

        return savedSale;
    }

    public Payment pay(
        UUID saleId,
        BigDecimal amountTendered
    ) {
        Sale sale = saleService.getSaleById(saleId);

        if (sale.getStatus() == SaleStatus.COMPLETED) {
            throw new IllegalStateException(
                "Sale has already been completed"
            );
        }

        if (amountTendered == null ||
            amountTendered.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new IllegalArgumentException(
                "Amount tendered must be greater than zero"
            );
        }

        if (amountTendered.compareTo(
            sale.getTotalAmount()
        ) < 0) {
            throw new IllegalArgumentException(
                "Insufficient amount provided"
            );
        }

        Payment payment = sale.getPayment();

        LocalDateTime paidAt = LocalDateTime.now(clock);

        payment.setAmountTendered(amountTendered);

        payment.setChangeAmount(
            amountTendered.subtract(sale.getTotalAmount())
        );

        payment.setPaidAt(paidAt);
        payment.setStatus(PaymentStatus.COMPLETED);

        sale.setCompletedAt(paidAt);
        sale.setStatus(SaleStatus.COMPLETED);

        paymentService.savePayment(payment);

        saleService.saveSale(sale);

        return payment;
    }
}
