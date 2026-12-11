package com.doj0.exception;

public class SaleNotFoundException extends RuntimeException {

    public SaleNotFoundException() {
        super("Sale not found");
    }

    public SaleNotFoundException(String message) {
        super(message);
    }
}
