package com.doj0.exception;

public class DuplicateDiscountException extends RuntimeException {

    public DuplicateDiscountException() {
        super("This discount already exists");
    }

    public DuplicateDiscountException(String message) {
        super(message);
    }
}
