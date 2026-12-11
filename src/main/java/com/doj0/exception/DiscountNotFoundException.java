package com.doj0.exception;

public class DiscountNotFoundException extends RuntimeException {

    public DiscountNotFoundException() {
        super("Discount not found");
    }

    public DiscountNotFoundException(String message) {
        super(message);
    }
}
