package com.doj0.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Product;
import com.doj0.dto.product.FilterProductDto;
import com.doj0.service.CartService;
import com.doj0.service.ProductService;

public class CartMenu {

    private final InputReader input;
    private final CartService cartService;
    private final ProductService productService;

    public CartMenu(
        InputReader input,
        CartService cartService,
        ProductService productService
    ) {
        this.input = input;
        this.cartService = cartService;
        this.productService = productService;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = input.readInt("Choose an option: ", 0, 4);

                switch (choice) {
                    case 1 -> viewCart();
                    case 2 -> addItem();
                    case 3 -> updateQuantity();
                    case 4 -> removeItem();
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

    private void viewCart() {
        try {
            printCart(cartService.getLatestCart());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addItem() {
        listActiveProducts();

        UUID productId = input.readUuid("Product id: ");
        int quantity = input.readInt(
            "Quantity: ",
            1,
            999999
        );

        try {
            CartItem item = cartService.addToCart(productId, quantity);

            System.out.println(
                "Added '" + item.getProduct().getName()
                + "' x" + item.getQuantity() + " to cart."
            );
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateQuantity() {
        UUID productId = input.readUuid("Product id: ");
        int quantity = input.readInt(
            "New quantity: ",
            1,
            999999
        );

        try {
            cartService.updateCartItemQuantity(productId, quantity);
            System.out.println("Cart item updated.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void removeItem() {
        UUID productId = input.readUuid("Product id: ");

        try {
            cartService.removeFromCart(productId);
            System.out.println("Cart item removed.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void listActiveProducts() {
        try {
            List<Product> products = productService.getProducts(
                new FilterProductDto(
                    null,
                    null,
                    null,
                    null,
                    null,
                    Boolean.TRUE,
                    null,
                    null
                )
            );

            if (products.isEmpty()) {
                System.out.println("No active products available.");
                return;
            }

            System.out.println();
            System.out.printf(
                "%-36s %-25s %10s %6s%n",
                "PRODUCT ID",
                "NAME",
                "PRICE",
                "STOCK"
            );

            for (Product product : products) {
                System.out.printf(
                    "%-36s %-25s %10s %6d%n",
                    product.getId(),
                    truncate(product.getName(), 25),
                    money(product.getPrice()),
                    product.getStockQuantity()
                );
            }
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
        System.out.println("Subtotal: " + money(subtotal));
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== CART ==========");
        System.out.println("1) View cart");
        System.out.println("2) Add item");
        System.out.println("3) Update item quantity");
        System.out.println("4) Remove item");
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
