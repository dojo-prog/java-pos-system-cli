package com.doj0.ui;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Scanner;
import java.util.UUID;

public class InputReader {

    private final Scanner scanner;

    public InputReader(InputStream inputStream) {
        this.scanner = new Scanner(inputStream);
    }

    public String readLine(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }

        return scanner.nextLine().trim();
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String value = readLine(prompt);

            if (!value.isBlank()) {
                return value;
            }

            System.out.println("Value is required.");
        }
    }

    public String readOptional(String prompt) {
        String value = readLine(prompt);
        return value.isBlank() ? null : value;
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);

            if (value >= min && value <= max) {
                return value;
            }

            System.out.println(
                "Enter a number between " + min + " and " + max + "."
            );
        }
    }

    public Integer readOptionalInt(String prompt) {
        while (true) {
            String value = readLine(prompt);

            if (value.isBlank()) {
                return null;
            }

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public BigDecimal readDecimal(String prompt) {
        while (true) {
            String value = readLine(prompt);

            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    public BigDecimal readOptionalDecimal(String prompt) {
        while (true) {
            String value = readLine(prompt);

            if (value.isBlank()) {
                return null;
            }

            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String value = readLine(prompt).toLowerCase();

            if (value.equals("y") || value.equals("yes")) {
                return true;
            }

            if (value.equals("n") || value.equals("no")) {
                return false;
            }

            System.out.println("Please answer y or n.");
        }
    }

    public UUID readUuid(String prompt) {
        while (true) {
            String value = readLine(prompt);

            try {
                return UUID.fromString(value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid id, please try again.");
            }
        }
    }

    public void close() {
        scanner.close();
    }

    public static class InputClosedException extends RuntimeException {

        public InputClosedException() {
            super("Input closed");
        }
    }
}
