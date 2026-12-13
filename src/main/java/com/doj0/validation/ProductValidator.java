package com.doj0.validation;

import com.doj0.dto.product.CreateProductDto;
import com.doj0.dto.product.UpdateProductDto;

public class ProductValidator extends Validator {

    public void validateCreate(CreateProductDto dto) {
        
        validateReqField(dto.getName(), "Name");
        validateReqField(dto.getPrice(), "Price");
        validateReqField(dto.getStockQuantity(), "Initial stock quantity");

        validateSize(dto.getName(), "Name", 2, 150);

        if (dto.getDescription() != null &&
            !dto.getDescription().isBlank()
        ) {
            validateSize(dto.getDescription(), "Description", 10, 355);
        }

        validateAmount(dto.getPrice(), "Price", 0, 999999);
        validateAmount(dto.getStockQuantity(), "Initial stock quantity", 0, 999999);
    } 

    public void validateUpdate(UpdateProductDto dto) {
        if (dto.getName() == null &&
            dto.getDescription() == null &&
            dto.getPrice() == null &&
            dto.getStockQuantity() == null &&
            dto.getActive() == null
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided. " +
                "No changes has been made" 
            );
        }
    }

    public void validateUpdateStock(int quantity) {
        validateAmount(quantity, "Quantity", 1, 9999);
    }

}
