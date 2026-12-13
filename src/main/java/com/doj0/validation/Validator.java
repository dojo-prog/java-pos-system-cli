package com.doj0.validation;

import java.math.BigDecimal;

public class Validator {

    protected void validateReqField(
        Object value, 
        String fieldName
    ) {
        if (value == null || 
            value.toString().isBlank()
        ) {
            throw new IllegalArgumentException(
                fieldName + " is required"
            );
        }
    }

    protected void validateSize(String value, String fieldName, int min) {
        if (value.length() < min) {
            throw new IllegalArgumentException(
                fieldName + " must be at least "
                + min + " characters long" 
            );
        }
    }

    protected void validateSize(String value, String fieldName, int min, int max) {
        if (value.length() < min) {
            throw new IllegalArgumentException(
                fieldName + " must be at least "
                + min + " characters long" 
            );
        }

        if (value.length() > max) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + max + " characters" 
            );
        }
    }

    protected  void validateAmount(BigDecimal value, String fieldName, BigDecimal min) {
        if (value.compareTo(min) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }
    }

    protected  void validateAmount(BigDecimal value, String fieldName, double min) {
        if (value.compareTo(BigDecimal.valueOf(min)) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }
    }

    protected  void validateAmount(Integer value, String fieldName, int min) {
        if (value.compareTo(Integer.valueOf(min)) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }
    }

    protected  void validateAmount(BigDecimal value, String fieldName, BigDecimal min, BigDecimal max) {
        if (value.compareTo(min) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }

        if (value.compareTo(max) > 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + max 
            );
        }
    }

    protected  void validateAmount(BigDecimal value, String fieldName, double min, double max) {
        if (value.compareTo(BigDecimal.valueOf(min)) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }

        if (value.compareTo(BigDecimal.valueOf(max)) > 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + max 
            );
        }
    }

    protected  void validateAmount(Integer value, String fieldName, int min, int max) {
        if (value.compareTo(Integer.valueOf(min)) < 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot be less than "
                + min 
            );
        }

        if (value.compareTo(Integer.valueOf(max)) > 0) {
            throw new IllegalArgumentException(
                fieldName + " cannot exceed "
                + max 
            );
        }
    }
}
