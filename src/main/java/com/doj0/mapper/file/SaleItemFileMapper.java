package com.doj0.mapper.file;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;

public class SaleItemFileMapper extends FileMapper {

    public SaleItem toSaleItem(
        String csvRow, 
        Map<UUID, Sale> sales
    ) {

        String[] cols = returnColumns(
            csvRow, 
            "Sale item", 
            7
        );

        try {
            UUID saleId = UUID.fromString(cols[0]);
            UUID productId = UUID.fromString(cols[1]);
            String sku = cols[2];
            String productName = cols[3];
            BigDecimal unitPrice = new BigDecimal(cols[4]);
            int quantity = Integer.parseInt(cols[5]);
            BigDecimal lineTotal = new BigDecimal(cols[6]);

            return new SaleItem(
                sales.get(saleId), 
                productId, 
                sku, 
                productName, 
                unitPrice, 
                quantity, 
                lineTotal
            );

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid cart sale item row data"
            );
        }
    }

    public String toCsvRow(SaleItem saleItem) {

        return String.join(",", 
            resolveColValue(saleItem.getSale().getId()),
            resolveColValue(saleItem.getProductId()),
            resolveColValue(saleItem.getSku()),
            resolveColValue(saleItem.getProductName()),
            resolveColValue(saleItem.getUnitPrice()),
            resolveColValue(saleItem.getQuantity()),
            resolveColValue(saleItem.getLineTotal())
        );
    }
}
