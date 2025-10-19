package com.ledger.services;

import java.util.Scanner;

public class InputValidator {
    public static Long readLongInput(Scanner scanner, String prompt) {
        System.out.println(prompt);
        if (!scanner.hasNextLong()) {
            System.out.println("Error: Invalid input. Please enter a valid number.");
            scanner.nextLine();
            return null;
        }
        long value = scanner.nextLong();
        scanner.nextLine();
        return value;
    }
    
    public static Float readFloatInput(Scanner scanner, String prompt) {
        System.out.println(prompt);
        if (!scanner.hasNextFloat()) {
            System.out.println("Error: Invalid input. Please enter a valid amount.");
            scanner.nextLine();
            return null;
        }
        float value = scanner.nextFloat();
        scanner.nextLine();
        return value;
    }
}
