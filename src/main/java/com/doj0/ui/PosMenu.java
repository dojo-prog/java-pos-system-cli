package com.doj0.ui;

public class PosMenu {

    private final InputReader input;

    private final ProductMenu productMenu;
    private final CartMenu cartMenu;
    private final CheckoutMenu checkoutMenu;
    private final SalesMenu salesMenu;

    public PosMenu(
        InputReader input,
        ProductMenu productMenu,
        CartMenu cartMenu,
        CheckoutMenu checkoutMenu,
        SalesMenu salesMenu
    ) {
        this.input = input;
        this.productMenu = productMenu;
        this.cartMenu = cartMenu;
        this.checkoutMenu = checkoutMenu;
        this.salesMenu = salesMenu;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = input.readInt("Choose an option: ", 0, 4);

                switch (choice) {
                    case 1 -> productMenu.run();
                    case 2 -> cartMenu.run();
                    case 3 -> checkoutMenu.run();
                    case 4 -> salesMenu.run();
                    case 0 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> {
                        // unreachable: readInt enforces the range
                    }
                }

            } catch (InputReader.InputClosedException e) {
                System.out.println();
                System.out.println("Goodbye.");
                return;
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== POS SYSTEM ==========");
        System.out.println("1) Products");
        System.out.println("2) Cart");
        System.out.println("3) Checkout");
        System.out.println("4) Sales");
        System.out.println("0) Exit");
    }
}
