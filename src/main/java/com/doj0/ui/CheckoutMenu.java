package com.doj0.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Product;
import com.doj0.domain.model.Sale;
import com.doj0.service.CartService;
import com.doj0.service.CheckoutService;
import com.doj0.service.SaleService;

public class CheckoutMenu {

    private final InputReader input;
    private final CartService cartService;
    private final CheckoutService checkoutService;
    private final SaleService saleService;

    public CheckoutMenu(
        InputReader input,
        CartService cartService,
        CheckoutService checkoutService,
        SaleService saleService
    ) {
        this.input = input;
        this.cartService = cartService;
        this.checkoutService = checkoutService;
        this.saleService = saleService;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = input.readInt("Choose an option: ", 0, 3);

                switch (choice) {
                    case 1 -> reviewCart();
                    case 2 -> checkoutAndPay();
                    case 3 -> payPendingSale();
                    case 0 -> {
                        return;
                    }
                    default -> {
                        // unreachable: readInt enforces the range
                    }
                }

            } catch (InputReader.InputClosedException e) {
                throw e;
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void reviewCart() {
        try {
            printCart(cartService.getLatestCart());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void checkoutAndPay() {
        Cart cart;

        try {
            cart = cartService.getLatestCart();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        Map<UUID, CartItem> items = cart.getItems();

        if (items == null || items.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        printCart(cart);

        if (!input.readYesNo("Proceed with checkout? (y/n): ")) {
            System.out.println("Checkout cancelled.");
            return;
        }

        Sale sale;

        try {
            sale = checkoutService.checkout();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        System.out.println();
        System.out.println("Sale created: " + sale.getId());
        System.out.println("Total due:    " + money(sale.getTotalAmount()));

        BigDecimal amountTendered = input.readDecimal(
            "Amount tendered: "
        );

        try {
            Payment payment = checkoutService.pay(
                sale.getId(),
                amountTendered
            );

            System.out.println("Payment completed.");
            System.out.println(
                "Change: " + money(payment.getChangeAmount())
            );
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println(
                "Sale remains pending: " + sale.getId()
            );
        }
    }

    private void payPendingSale() {
        UUID saleId = input.readUuid("Sale id: ");

        Sale sale;

        try {
            sale = saleService.getSaleById(saleId);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        if (sale.getStatus() == SaleStatus.COMPLETED) {
            System.out.println("This sale has already been completed.");
            return;
        }

        System.out.println("Total due: " + money(sale.getTotalAmount()));

        BigDecimal amountTendered = input.readDecimal(
            "Amount tendered: "
        );

        try {
            Payment payment = checkoutService.pay(
                saleId,
                amountTendered
            );

            System.out.println("Payment completed.");
            System.out.println(
                "Change: " + money(payment.getChangeAmount())
            );
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void printCart(Cart cart) {
        Map<UUID, CartItem> items = cart.getItems();

        if (items == null || items.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        System.out.println();
        System.out.printf(
            "%-36s %-25s %10s %6s %12s%n",
            "PRODUCT ID",
            "NAME",
            "UNIT",
            "QTY",
            "LINE TOTAL"
        );

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem item : items.values()) {
            Product product = item.getProduct();

            if (product == null) {
                continue;
            }

            BigDecimal lineTotal = product.getPrice().multiply(
                BigDecimal.valueOf(item.getQuantity())
            );
            subtotal = subtotal.add(lineTotal);

            System.out.printf(
                "%-36s %-25s %10s %6d %12s%n",
                product.getId(),
                truncate(product.getName(), 25),
                money(product.getPrice()),
                item.getQuantity(),
                money(lineTotal)
            );
        }

        System.out.println("---------------------------------------"
            + "---------------------------------------");
        System.out.println("Total: " + money(subtotal));
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== CHECKOUT ==========");
        System.out.println("1) Review cart");
        System.out.println("2) Checkout and pay");
        System.out.println("3) Pay pending sale");
        System.out.println("0) Back");
    }

    private String money(BigDecimal value) {
        if (value == null) {
            return "-";
        }

        return value
            .setScale(2, RoundingMode.HALF_UP)
            .toPlainString();
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }

        if (value.length() <= max) {
            return value;
        }

        return value.substring(0, max - 3) + "...";
    }
}
