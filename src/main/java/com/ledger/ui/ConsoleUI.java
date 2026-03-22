package com.ledger.ui;

import com.ledger.AppContext;
import com.ledger.services.ClientService;
import com.ledger.services.DebtService;
import com.ledger.services.InterestService;
import com.ledger.services.ReportService;
import com.ledger.services.TransactionService;

import java.util.Scanner;
import java.util.logging.Logger;

public class ConsoleUI {
    private static final Logger logger = Logger.getLogger(ConsoleUI.class.getName());
    private final Scanner scanner;

    private final MenuHandler menuHandler;

    private boolean running;

    public ConsoleUI() {
        this(new AppContext());
    }

    public ConsoleUI(AppContext appContext) {
        if (appContext == null) {
            throw new IllegalArgumentException("appContext cannot be null");
        }

        this.scanner = new Scanner(System.in);
        this.running = false;

        InputValidator inputValidator = new InputValidator(scanner);
        DisplayFormatter displayFormatter = new DisplayFormatter();

        ClientService clientService = appContext.clientService;
        DebtService debtService = appContext.debtService;
        TransactionService transactionService = appContext.transactionService;
        ReportService reportService = appContext.reportService;
        InterestService interestService = appContext.interestService;

        this.menuHandler = new MenuHandler(
                inputValidator,
                displayFormatter,
                clientService,
                debtService,
                transactionService,
                reportService,
                interestService
        );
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
        System.out.println("║  1. Clients (Select/Manage)                            ║");
        System.out.println("║  2. Add Client                                         ║");
        System.out.println("║  3. Update Client                                      ║");
        System.out.println("║  4. Delete Client                                      ║");
        System.out.println("║  5. Exit                                               ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.print("Enter your choice: ");
    }

    private void handleUserInput() {
        try {
            String input = scanner.nextLine().trim();
            int choice = Integer.parseInt(input);

            running = menuHandler.handleMenuChoice(choice);

            if (!running) {
                System.out.println("Exiting application...");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice. Please enter a number (1-5).");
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
