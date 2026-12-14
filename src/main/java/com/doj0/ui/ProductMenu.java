package com.doj0.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.enums.sort.ProductSortBy;
import com.doj0.domain.enums.sort.SortOrder;
import com.doj0.domain.model.Product;
import com.doj0.dto.product.CreateProductDto;
import com.doj0.dto.product.FilterProductDto;
import com.doj0.dto.product.UpdateProductDto;
import com.doj0.service.ProductService;

public class ProductMenu {

    private final InputReader input;
    private final ProductService productService;

    public ProductMenu(
        InputReader input,
        ProductService productService
    ) {
        this.input = input;
        this.productService = productService;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = input.readInt("Choose an option: ", 0, 6);

                switch (choice) {
                    case 1 -> listProducts();
                    case 2 -> viewProduct();
                    case 3 -> createProduct();
                    case 4 -> updateProduct();
                    case 5 -> deleteProduct();
                    case 6 -> stockMenu();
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

    private void listProducts() {
        String search = input.readOptional(
            "Search by name (blank for all): "
        );
        BigDecimal minPrice = input.readOptionalDecimal(
            "Minimum price (blank for none): "
        );
        BigDecimal maxPrice = input.readOptionalDecimal(
            "Maximum price (blank for none): "
        );
        boolean outOfStock = input.readYesNo(
            "Only out of stock? (y/n): "
        );
        boolean lowStock = input.readYesNo(
            "Only low stock? (y/n): "
        );
        boolean activeOnly = input.readYesNo(
            "Only active products? (y/n): "
        );
        ProductSortBy sortBy = chooseSortBy();
        SortOrder sortOrder = chooseSortOrder();

        FilterProductDto filters = new FilterProductDto(
            search,
            minPrice,
            maxPrice,
            outOfStock ? Boolean.TRUE : null,
            lowStock ? Boolean.TRUE : null,
            activeOnly ? Boolean.TRUE : null,
            sortBy,
            sortOrder
        );

        try {
            printProducts(productService.getProducts(filters));
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewProduct() {
        UUID id = input.readUuid("Product id: ");

        try {
            printProductDetails(productService.getProductById(id));
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void createProduct() {
        String name = input.readNonBlank("Name: ");
        String description = input.readOptional(
            "Description (blank for none): "
        );
        BigDecimal price = input.readDecimal("Price: ");
        int stock = input.readInt(
            "Initial stock quantity: ",
            0,
            999999
        );
        boolean active = input.readYesNo("Active? (y/n): ");

        try {
            Product product = productService.createProduct(
                new CreateProductDto(
                    name,
                    description,
                    price,
                    stock,
                    active
                )
            );

            System.out.println("Product created: " + product.getId());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateProduct() {
        UUID id = input.readUuid("Product id: ");

        String name = input.readOptional(
            "New name (blank to keep): "
        );
        String description = input.readOptional(
            "New description (blank to keep): "
        );
        BigDecimal price = input.readOptionalDecimal(
            "New price (blank to keep): "
        );
        Integer stock = input.readOptionalInt(
            "New stock quantity (blank to keep): "
        );
        Boolean active = readOptionalYesNo(
            "Active? (y/n/blank to keep): "
        );

        try {
            Product product = productService.updateProduct(
                id,
                new UpdateProductDto(
                    name,
                    description,
                    price,
                    stock,
                    active
                )
            );

            System.out.println("Product updated: " + product.getId());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        UUID id = input.readUuid("Product id: ");

        Product product;
        try {
            product = productService.getProductById(id);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        if (!input.readYesNo(
            "Delete '" + product.getName() + "'? (y/n): "
        )) {
            System.out.println("Delete cancelled.");
            return;
        }

        try {
            productService.deleteProduct(id);
            System.out.println("Product deleted.");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void stockMenu() {
        while (true) {
            System.out.println();
            System.out.println("----- STOCK -----");
            System.out.println("1) Add stock");
            System.out.println("2) Reduce stock");
            System.out.println("3) Set stock quantity");
            System.out.println("0) Back");

            int choice = input.readInt("Choose an option: ", 0, 3);

            if (choice == 0) {
                return;
            }

            UUID id = input.readUuid("Product id: ");
            int quantity = input.readInt(
                "Quantity: ",
                1,
                9999
            );

            try {
                Product product = switch (choice) {
                    case 1 -> productService.addStock(id, quantity);
                    case 2 -> productService.reduceStock(id, quantity);
                    case 3 -> productService.updateStock(id, quantity);
                    default -> throw new IllegalStateException(
                        "Invalid option"
                    );
                };

                System.out.println(
                    "Stock updated: " + product.getStockQuantity()
                );
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private ProductSortBy chooseSortBy() {
        System.out.println("Sort by:");
        System.out.println("0) Default");
        System.out.println("1) Created at");
        System.out.println("2) Name");
        System.out.println("3) Price");
        System.out.println("4) Stock quantity");

        int choice = input.readInt("Sort option: ", 0, 4);

        return switch (choice) {
            case 1 -> ProductSortBy.CREATED_AT;
            case 2 -> ProductSortBy.NAME;
            case 3 -> ProductSortBy.PRICE;
            case 4 -> ProductSortBy.STOCK_QUANTITY;
            default -> null;
        };
    }

    private SortOrder chooseSortOrder() {
        System.out.println("Sort order:");
        System.out.println("0) Default");
        System.out.println("1) Ascending");
        System.out.println("2) Descending");

        int choice = input.readInt("Order option: ", 0, 2);

        return switch (choice) {
            case 1 -> SortOrder.ASC;
            case 2 -> SortOrder.DESC;
            default -> null;
        };
    }

    private Boolean readOptionalYesNo(String prompt) {
        while (true) {
            String value = input.readLine(prompt).toLowerCase();

            if (value.isBlank()) {
                return null;
            }

            if (value.equals("y") || value.equals("yes")) {
                return true;
            }

            if (value.equals("n") || value.equals("no")) {
                return false;
            }

            System.out.println("Please answer y, n, or leave blank.");
        }
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.println();
        System.out.printf(
            "%-36s %-18s %-25s %10s %6s %6s%n",
            "ID",
            "SKU",
            "NAME",
            "PRICE",
            "STOCK",
            "ACTIVE"
        );

        for (Product product : products) {
            System.out.printf(
                "%-36s %-18s %-25s %10s %6d %6s%n",
                product.getId(),
                truncate(product.getSku(), 18),
                truncate(product.getName(), 25),
                money(product.getPrice()),
                product.getStockQuantity(),
                product.isActive() ? "yes" : "no"
            );
        }
    }

    private void printProductDetails(Product product) {
        System.out.println();
        System.out.println("----- PRODUCT -----");
        System.out.println("Id:          " + product.getId());
        System.out.println("Sku:         " + product.getSku());
        System.out.println("Name:        " + product.getName());
        System.out.println("Description: " + product.getDescription());
        System.out.println("Price:       " + money(product.getPrice()));
        System.out.println("Stock:       " + product.getStockQuantity());
        System.out.println(
            "Active:      " + (product.isActive() ? "yes" : "no")
        );
        System.out.println("Created at:  " + product.getCreatedAt());
        System.out.println("Updated at:  " + product.getUpdatedAt());
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== PRODUCTS ==========");
        System.out.println("1) List / search products");
        System.out.println("2) View product");
        System.out.println("3) Create product");
        System.out.println("4) Update product");
        System.out.println("5) Delete product");
        System.out.println("6) Adjust stock");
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
