package com.doj0.mapper.file;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FileMapper {

    protected String[] returnColumns(
        String csvRow,
        String entityName,
        int columnCount
    ) {
        if (csvRow.length() == 0) {
            throw new IllegalArgumentException(
                entityName + " CSV row cannot be empty"
            );
        }

        String[] cols = csvRow.split(",", -1);

        if (cols.length != columnCount) {
            throw new IllegalArgumentException(
                "Invalid " + entityName 
                + " item csv column count"
            );
        }

        return cols;
    }

    protected Object resolveBlank(Object value) {
        return value.toString().isBlank() 
            ? null 
            : value;
    }

    protected LocalDate resolveBlank(LocalDate value) {
        return value.toString().isBlank() 
            ? null 
            : value;
    }

    protected LocalDateTime resolveBlank(LocalDateTime value) {
        return value.toString().isBlank() 
            ? null 
            : value;
    }

    protected String resolveColValue(Object obj) {
        return obj == null
            ? ""
            : obj.toString();
    }

    protected String resolveColValue(String value) {
        return value == null
            ? ""
            : value;
    }

    protected String resolveColValue(int value) {
        return String.valueOf(value);
    }

    protected String resolveColValue(boolean value) {
        return String.valueOf(value);
    }
}
