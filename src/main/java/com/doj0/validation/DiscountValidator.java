package com.doj0.validation;

import com.doj0.domain.enums.DiscountType;
import com.doj0.dto.discount.CreateDiscountDto;
import com.doj0.dto.discount.UpdateDiscountDto;

public class DiscountValidator extends Validator {

    public void validateCreate(CreateDiscountDto dto) {

        validateReqField(dto.getName(), "Discount name");
        validateReqField(dto.getType(), "Discount type");
        validateReqField(dto.getValue(), "Value");
        validateReqField(dto.getMinimumPurchase(), "Minimum purchase threshold");

        validateSize(dto.getName(), "Name", 2, 150);
        
        if (dto.getType() == DiscountType.FIXED_AMOUNT) {
            validateAmount(dto.getValue(), "Value", 1, 99999);
        } else if (dto.getType() == DiscountType.PERCENTAGE) {
            validateAmount(dto.getValue(), "Value", 1, 100);
        }

        validateAmount(dto.getMinimumPurchase(), "Minimum purchase threshold", 1, 9999);
    }

    public void validateUpdate(UpdateDiscountDto dto) {
        if (dto.getName() == null &&
            dto.getType() == null &&
            dto.getValue() == null &&
            dto.getMinimumPurchase() == null &&
            dto.getActive() == null 
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided. " +
                "No changes has been made" 
            );
        }
    }
}
