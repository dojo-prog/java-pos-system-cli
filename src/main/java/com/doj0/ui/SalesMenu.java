package com.doj0.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import com.doj0.domain.enums.SaleStatus;
import com.doj0.domain.enums.sort.SaleSortBy;
import com.doj0.domain.enums.sort.SortOrder;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;
import com.doj0.dto.sale.FilterSaleDto;
import com.doj0.service.SaleService;

public class SalesMenu {

    private final InputReader input;
    private final SaleService saleService;

    public SalesMenu(
        InputReader input,
        SaleService saleService
    ) {
        this.input = input;
        this.saleService = saleService;
    }

    public void run() {
        while (true) {
            printMenu();

            try {
                int choice = input.readInt("Choose an option: ", 0, 2);

                switch (choice) {
                    case 1 -> listSales();
                    case 2 -> viewSale();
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

    private void listSales() {
        SaleStatus status = chooseStatus();
        SaleSortBy sortBy = chooseSortBy();
        SortOrder sortOrder = chooseSortOrder();

        try {
            printSales(
                saleService.getSales(
                    new FilterSaleDto(status, sortBy, sortOrder)
                )
            );
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewSale() {
        UUID id = input.readUuid("Sale id: ");

        try {
            printSaleDetails(saleService.getSaleById(id));
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private SaleStatus chooseStatus() {
        System.out.println("Filter by status:");
        System.out.println("0) Any");
        System.out.println("1) Pending");
        System.out.println("2) Completed");
        System.out.println("3) Cancelled");

        int choice = input.readInt("Status option: ", 0, 3);

        return switch (choice) {
            case 1 -> SaleStatus.PENDING;
            case 2 -> SaleStatus.COMPLETED;
            case 3 -> SaleStatus.CANCELLED;
            default -> null;
        };
    }

    private SaleSortBy chooseSortBy() {
        System.out.println("Sort by:");
        System.out.println("0) Default");
        System.out.println("1) Completed at");
        System.out.println("2) Total amount");

        int choice = input.readInt("Sort option: ", 0, 2);

        return switch (choice) {
            case 1 -> SaleSortBy.COMPLETED_AT;
            case 2 -> SaleSortBy.TOTAL_AMOUNT;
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

    private void printSales(List<Sale> sales) {
        if (sales.isEmpty()) {
            System.out.println("No sales found.");
            return;
        }

        System.out.println();
        System.out.printf(
            "%-36s %-12s %12s %-22s%n",
            "ID",
            "STATUS",
            "TOTAL",
            "COMPLETED AT"
        );

        for (Sale sale : sales) {
            System.out.printf(
                "%-36s %-12s %12s %-22s%n",
                sale.getId(),
                sale.getStatus(),
                money(sale.getTotalAmount()),
                sale.getCompletedAt() == null
                    ? "-"
                    : sale.getCompletedAt().toString()
            );
        }
    }

    private void printSaleDetails(Sale sale) {
        Payment payment = sale.getPayment();

        System.out.println();
        System.out.println("----- SALE -----");
        System.out.println("Id:            " + sale.getId());
        System.out.println("Receipt:       " + sale.getReceiptNumber());
        System.out.println("Status:        " + sale.getStatus());
        System.out.println("Subtotal:      " + money(sale.getSubtotal()));
        System.out.println(
            "Discount:      " + money(sale.getDiscountAmount())
        );
        System.out.println("Total:         " + money(sale.getTotalAmount()));
        System.out.println("Completed at:  " + sale.getCompletedAt());

        System.out.println();
        System.out.println("----- PAYMENT -----");

        if (payment == null) {
            System.out.println("No payment recorded.");
        } else {
            System.out.println("Method:        " + payment.getMethod());
            System.out.println("Status:        " + payment.getStatus());
            System.out.println(
                "Amount due:    " + money(payment.getAmountDue())
            );
            System.out.println(
                "Tendered:      " + money(payment.getAmountTendered())
            );
            System.out.println(
                "Change:        " + money(payment.getChangeAmount())
            );
            System.out.println("Paid at:       " + payment.getPaidAt());
        }

        System.out.println();
        System.out.println("----- ITEMS -----");

        List<SaleItem> items = sale.getItems();

        if (items == null || items.isEmpty()) {
            System.out.println("No items recorded.");
            return;
        }

        for (SaleItem item : items) {
            System.out.printf(
                "%-25s x%-4d @ %10s = %12s%n",
                truncate(item.getProductName(), 25),
                item.getQuantity(),
                money(item.getUnitPrice()),
                money(item.getLineTotal())
            );
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== SALES ==========");
        System.out.println("1) List sales");
        System.out.println("2) View sale details");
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
