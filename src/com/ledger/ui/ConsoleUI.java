package com.ledger.ui;
import java.util.Scanner;
import java.util.logging.Logger;

public class ConsoleUI {
    private static final Logger logger = Logger.getLogger(ConsoleUI.class.getName());
    private final Scanner scanner;
    private boolean running;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.running = false;
    }

    public void start() {
        running = true;
        logger.info("Starting Console UI...");
        
        while (running) {
            displayMainMenu();
            handleUserInput();
        }
        
        cleanup();
    }

    private void displayMainMenu() {
        System.out.println("\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║                    MAIN MENU                           ║");
        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("║  1. View Debtors                                       ║");
        System.out.println("║  2. Add Debtor                                         ║");
        System.out.println("║  3. Update Debtor                                      ║");
        System.out.println("║  4. Delete Debtor                                      ║");
        System.out.println("║  5. Exit                                               ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.print("Enter your choice: ");
    }

    private void handleUserInput() {
        try {
            String input = scanner.nextLine().trim();
            // TODO: Implement menu handling logic
            if ("5".equals(input)) {
                running = false;
                System.out.println("Exiting application...");
            }
        } catch (Exception e) {
            logger.warning("Error handling user input: " + e.getMessage());
            System.out.println("Invalid input. Please try again.");
        }
    }

    private void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
        logger.info("Console UI closed");
    }
}
