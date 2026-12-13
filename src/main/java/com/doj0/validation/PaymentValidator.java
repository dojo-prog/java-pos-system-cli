package com.doj0.validation;

import com.doj0.domain.enums.PaymentStatus;
import com.doj0.dto.payment.UpdatePaymentDto;

public class PaymentValidator extends Validator {

    public void validateUpdate(UpdatePaymentDto dto) {
        if (dto.getMethod() == null &&
            dto.getStatus() == null
        ) {
            throw new IllegalArgumentException(
                "At least one field must be provided. " +
                "No changes has been made" 
            );
        }
    }

    public void validateStatusTransition(
        PaymentStatus currentStatus, 
        PaymentStatus newStatus
    ) {
        boolean isAllowed = switch (currentStatus) {
            case PENDING -> 
                newStatus == PaymentStatus.COMPLETED ||
                newStatus == PaymentStatus.FAILED;
            case FAILED -> 
                newStatus == PaymentStatus.COMPLETED;
            case COMPLETED -> false;
            default -> false;
        };
        if (!isAllowed) {
            throw new IllegalArgumentException(
                "Invalid status transition from "
                + currentStatus + " to " + newStatus
            );
        }
    }
}
