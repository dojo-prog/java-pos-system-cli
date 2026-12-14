package com.doj0.mapper.file;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import com.doj0.domain.model.Product;

public class ProductFileMapper extends FileMapper {

    public Product toProduct(String csvRow) {
        
        String[] cols = returnColumns(
            csvRow, 
            "Product",
            9
        ); 

        try {
            UUID id = UUID.fromString(cols[0]);
            String sku = cols[1];
            String name = cols[2];
            String description = cols[3];
            BigDecimal price = new BigDecimal(cols[4]);
            int stockQuantity = Integer.parseInt(cols[5]);
            boolean active = Boolean.parseBoolean(cols[6]);
            LocalDateTime createdAt 
                = LocalDateTime.parse(cols[7]);
            LocalDateTime updatedAt 
                = cols[8].isBlank()
                    ? null
                    : LocalDateTime.parse(cols[8]);

            return new Product(
                id, 
                sku, 
                name, 
                description, 
                price, 
                stockQuantity, 
                active, 
                createdAt, 
                updatedAt
            );

        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid product csv data",
                e
            );
        }
    }

    public String toCsvRow(Product product) {
        return String.join(",", 
            resolveColValue(product.getId()),    
            resolveColValue(product.getSku()),    
            resolveColValue(product.getName()),    
            resolveColValue(product.getDescription()),    
            resolveColValue(product.getPrice()),    
            resolveColValue(product.getStockQuantity()),    
            resolveColValue(product.isActive()),    
            resolveColValue(product.getCreatedAt()),    
            resolveColValue(product.getUpdatedAt())    
        );
    }
}
