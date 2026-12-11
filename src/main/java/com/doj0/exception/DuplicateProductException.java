package com.doj0.exception;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException() {
        super("This product already exists");
    }

    public DuplicateProductException(String message) {
        super(message);
    }
}
