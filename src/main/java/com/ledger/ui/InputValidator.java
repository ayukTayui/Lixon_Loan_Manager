package com.ledger.ui;

import java.util.Scanner;

public class InputValidator {
    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    private static final String INVALID_NUMBER_MESSAGE = "Invalid input. Please enter a valid number.";
    private static final String RANGE_MESSAGE_PREFIX = "Please enter a number between ";

    /**
     * Validates and returns a long within the specified range.
     */
    public long getValidLong(String prompt, long min, long max) {
        if (min > max) {
            throw new IllegalArgumentException("min must be <= max");
        }

        final String rangeMessage = RANGE_MESSAGE_PREFIX + min + " and " + max + ".";

        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                long value = Long.parseLong(input);

                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println(rangeMessage);
            } catch (NumberFormatException e) {
                System.out.println(INVALID_NUMBER_MESSAGE);
            }
        }
    }

    /**
     * Validates and returns an integer within the specified range.
     * Prefer {@link #getValidLong(String, long, long)} when validating IDs or other long values.
     */
    public int getValidInteger(String prompt, int min, int max) {
        long value = getValidLong(prompt, min, max);
        return (int) value;
    }

    /**
     * Validates and returns a positive double value (for amounts).
     */
    public double getValidAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                double value = Double.parseDouble(input);
                
                if (value > 0) {
                    return value;
                }
                System.out.println("Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid amount.");
            }
        }
    }

    /**
     * Validates and returns a non-empty string.
     */
    public String getValidString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    /**
     * Validates and returns a string with a minimum length requirement.
     */
    public String getValidString(String prompt, int minLength) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            
            if (input.length() >= minLength) {
                return input;
            }
            System.out.println("Input must be at least " + minLength + " characters long.");
        }
    }

    /**
     * Returns a trimmed string, or null if the user enters nothing.
     */
    public String getOptionalString(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? null : input;
    }

    /**
     * Validates yes/no confirmation.
     */
    public boolean getConfirmation(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }
}
