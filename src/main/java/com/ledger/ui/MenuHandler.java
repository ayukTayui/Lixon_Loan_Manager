package com.ledger.ui;

import com.ledger.models.Client;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;
import com.ledger.services.ClientService;
import com.ledger.services.DebtService;
import com.ledger.services.InterestService;
import com.ledger.services.ReportService;
import com.ledger.services.TransactionService;
import com.ledger.utils.TableFormatter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

public class MenuHandler {
    private static final Logger logger = Logger.getLogger(MenuHandler.class.getName());

    // Dependencies
    private final InputValidator inputValidator;
    private final DisplayFormatter displayFormatter;

    private final ClientService clientService;
    private final DebtService debtService;
    private final TransactionService transactionService;
    private final ReportService reportService;
    private final InterestService interestService;

    public MenuHandler(InputValidator inputValidator,
                       DisplayFormatter displayFormatter,
                       ClientService clientService,
                       DebtService debtService,
                       TransactionService transactionService,
                       ReportService reportService,
                       InterestService interestService) {
        if (inputValidator == null || displayFormatter == null ||
            clientService == null || debtService == null || transactionService == null ||
            reportService == null || interestService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }
        this.inputValidator = inputValidator;
        this.displayFormatter = displayFormatter;
        this.clientService = clientService;
        this.debtService = debtService;
        this.transactionService = transactionService;
        this.reportService = reportService;
        this.interestService = interestService;
    }

    public boolean handleMenuChoice(int choice) {
        logger.info("Processing menu choice: " + choice);

        try {
            switch (choice) {
                case 1:
                    handleClientsMenu();
                    break;
                case 2:
                    handleAddClient();
                    break;
                case 3:
                    handleUpdateClient();
                    break;
                case 4:
                    handleDeleteClient();
                    break;
                case 5:
                    return handleExit();
                default:
                    System.out.println("Invalid choice. Please select 1-5.");
            }
        } catch (Exception e) {
            logger.severe("Error processing menu choice: " + e.getMessage());
            System.out.println("An error occurred: " + e.getMessage());
        }

        return true;
    }

    private void handleClientsMenu() {
        System.out.println("\n=== CLIENTS ===");

        try {
            List<Client> clientsList = clientService.getAllClients();

            if (clientsList.isEmpty()) {
                System.out.println("No clients found in the system.");
                return;
            }

            TableFormatter tf = new TableFormatter()
                    .setTitle("CLIENTS")
                    .setHeaders("ID", "Name", "Contact", "Email", "Registered");

            for (Client c : clientsList) {
                tf.addRow(
                        c.getClientId(),
                        c.getName(),
                        c.getContact(),
                        (c.getEmail() == null || c.getEmail().trim().isEmpty()) ? "-" : c.getEmail(),
                        c.getRegistrationDate() == null ? "-" : c.getRegistrationDate().toString()
                );
            }

            tf.print();

            long clientId = inputValidator.getValidLong(
                    "Enter client ID to manage (or 0 to go back): ", 0, Long.MAX_VALUE);

            if (clientId == 0) {
                return;
            }

            Client selected = clientService.getClient(clientId);
            handleClientSubMenu(selected);

        } catch (Exception e) {
            logger.warning("Error in clients menu: " + e.getMessage());
            System.out.println("Failed to load clients. Please try again.");
        }
    }

    private void handleClientSubMenu(Client client) {
        boolean inClientMenu = true;

        while (inClientMenu) {
            System.out.println("\n=== CLIENT MENU ===");
            System.out.println("Client: " + client.getName() + " (ID: " + client.getClientId() + ")");
            System.out.println("1. View Debts");
            System.out.println("2. Create Debt (Opening Loan)");
            System.out.println("3. Generate Client Statement");
            System.out.println("4. Back");

            int choice = inputValidator.getValidInteger("Choose option (1-4): ", 1, 4);

            try {
                switch (choice) {
                    case 1:
                        handleClientDebtsFlow(client.getClientId());
                        break;
                    case 2:
                        handleCreateDebtWithOpeningLoan(client.getClientId());
                        break;
                    case 3:
                        handleGenerateClientStatement(client.getClientId());
                        break;
                    case 4:
                        inClientMenu = false;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                logger.warning("Client menu error: " + e.getMessage());
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void handleClientDebtsFlow(long clientId) {
        while (true) {
            System.out.println("\n=== CLIENT DEBTS ===");

            List<Debt> debts = debtService.getClientDebts(clientId);

            if (debts.isEmpty()) {
                System.out.println("This client has no debts.");
                return;
            }

            TableFormatter tf = new TableFormatter()
                    .setTitle("DEBTS")
                    .setHeaders("Debt ID", "Description", "Balance", "Rate", "Start", "Due", "Status");

            for (Debt d : debts) {
                tf.addRow(
                        d.getDebtId(),
                        d.getDescription() == null ? "-" : d.getDescription(),
                        String.format("%.2f", d.getCurrentBalance()),
                        String.format("%.4f", d.getInterestRate()),
                        d.getStartDate() == null ? "-" : d.getStartDate().toString(),
                        d.getDueDate() == null ? "-" : d.getDueDate().toString(),
                        d.getStatus() == null ? "-" : d.getStatus().name()
                );
            }

            tf.print();

            long debtId = inputValidator.getValidLong(
                    "Enter Debt ID to manage (or 0 to go back): ", 0, Long.MAX_VALUE);

            if (debtId == 0) {
                return;
            }

            boolean belongsToClient = debts.stream().anyMatch(d -> d.getDebtId() == debtId);
            if (!belongsToClient) {
                System.out.println("Invalid Debt ID. Please select a debt from this client's list.");
                continue;
            }

            Debt selectedDebt = debtService.getDebt(debtId);
            handleDebtSubMenu(selectedDebt);
        }
    }

    private void handleCreateDebtWithOpeningLoan(long clientId) {
        System.out.println("\n=== CREATE DEBT (OPENING LOAN) ===");

        String debtDescription = inputValidator.getOptionalString("Enter debt description (optional): ");
        double interestRate = inputValidator.getValidAmount("Enter interest rate as decimal (e.g., 0.05): ");

        // New: Prompt for immediate interest if rate > 0
        boolean applyImmediateInterest = false;
        if (interestRate > 0) {
            System.out.print("Apply interest immediately when creating this debt? (y/n): ");
            String response = inputValidator.getValidString("").trim().toLowerCase();
            applyImmediateInterest = response.equals("y");
        }

        LocalDate dueDate = null;
        String dueRaw = inputValidator.getOptionalString("Enter due date YYYY-MM-DD (optional): ");
        if (dueRaw != null && !dueRaw.trim().isEmpty()) {
            try {
                dueDate = LocalDate.parse(dueRaw.trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Expected YYYY-MM-DD. Debt not created.");
                return;
            }
        }

        double principal = inputValidator.getValidAmount("Enter opening principal amount: ");
        String txDescription = inputValidator.getOptionalString("Enter opening transaction description (optional): ");
        String reference = inputValidator.getOptionalString("Enter reference number (optional): ");

        Debt created = debtService.createDebtWithOpeningLoan(
                clientId,
                debtDescription,
                interestRate,
                dueDate,
                principal,
                txDescription
        );

        // New: Apply immediate interest if chosen
        if (applyImmediateInterest) {
            try {
                // Assume 1 month for "first period"; adjust as needed (e.g., prompt for months)
                interestService.applyInterest(created.getDebtId(), 1);
                System.out.println("Initial interest applied successfully.");
            } catch (Exception e) {
                System.out.println("Failed to apply initial interest: " + e.getMessage());
                // Optional: Offer to rollback or continue
            }
        }

        System.out.println("Debt created successfully. Debt ID: " + created.getDebtId());
    }

    private void handleDebtSubMenu(Debt debt) {
        boolean inDebtMenu = true;

        while (inDebtMenu) {
            Debt freshDebt = debtService.getDebtWithTransactions(debt.getDebtId());

            System.out.println("\n=== DEBT MENU ===");
            System.out.println("Debt ID: " + freshDebt.getDebtId());
            System.out.println("Description: " + (freshDebt.getDescription() == null ? "-" : freshDebt.getDescription()));
            System.out.println("Balance: " + String.format("%.2f", freshDebt.getCurrentBalance()));
            System.out.println("Rate: " + String.format("%.4f", freshDebt.getInterestRate()));
            System.out.println("Status: " + (freshDebt.getStatus() == null ? "-" : freshDebt.getStatus().name()));

            printTransactionsTable(freshDebt.getTransactions());

            System.out.println("\n1. Record Loan");
            System.out.println("2. Record Payment");
            System.out.println("3. Record Interest");
            System.out.println("4. Delete Transaction (soft delete)");
            System.out.println("5. Back");

            int choice = inputValidator.getValidInteger("Choose option (1-5): ", 1, 5);

            try {
                switch (choice) {
                    case 1:
                        handleRecordLoan(freshDebt.getDebtId());
                        break;
                    case 2:
                        handleRecordPayment(freshDebt.getDebtId());
                        break;
                    case 3:
                        handleRecordInterest(freshDebt.getDebtId());
                        break;
                    case 4:
                        handleSoftDeleteTransactionFlow(freshDebt.getDebtId());
                        break;
                    case 5:
                        inDebtMenu = false;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (Exception e) {

            logger.warning("Debt menu error: " + e.getMessage());
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void handleRecordLoan(long debtId) {
        System.out.println("\n=== RECORD LOAN ===");
        double amount = inputValidator.getValidAmount("Enter loan amount: ");

        String description = inputValidator.getOptionalString("Enter description (optional): ");
        // String reference = inputValidator.getOptionalString("Enter reference number (optional): ");

        transactionService.recordLoan(debtId, amount, description);

        System.out.println("Loan recorded successfully.");
    }

    private void handleRecordPayment(long debtId) {
        System.out.println("\n=== RECORD PAYMENT ===");
        double amount = inputValidator.getValidAmount("Enter payment amount: ");

        String description = inputValidator.getOptionalString("Enter description (optional): ");
      //  String reference = inputValidator.getOptionalString("Enter reference number (optional): ");

        transactionService.recordPayment(debtId, amount, description);

        System.out.println("Payment recorded successfully.");
    }

    private void handleRecordInterest(long debtId) {
        System.out.println("\n=== RECORD INTEREST ===");
        double amount = inputValidator.getValidAmount("Enter interest amount: ");

        String description = inputValidator.getOptionalString("Enter description (optional): ");

        transactionService.recordInterest(debtId, amount, description);

        System.out.println("Interest recorded successfully.");
    }

     private void handleSoftDeleteTransactionFlow(long debtId) {
        System.out.println("\n=== SOFT DELETE TRANSACTION ===");

        Debt debt = debtService.getDebtWithTransactions(debtId);
        printTransactionsTable(debt.getTransactions());

        if (debt.getTransactions() == null || debt.getTransactions().isEmpty()) {
            return;
        }

        long txId = inputValidator.getValidLong("Enter Transaction ID to delete (or 0 to cancel): ", 0, Long.MAX_VALUE);
        if (txId == 0) {
            return;
        }

        String reason = inputValidator.getValidString("Enter deletion reason: ");

        transactionService.deleteTransaction(txId, reason);

        System.out.println("Transaction soft-deleted.");
    }

    private void printTransactionsTable(List<Transaction> txs) {
        System.out.println("\n--- TRANSACTIONS (non-deleted) ---");

        if (txs == null || txs.isEmpty()) {
            System.out.println("No transactions found for this debt.");
            return;
        }

        TableFormatter tf = new TableFormatter()
                .setTitle("TRANSACTIONS")
                .setHeaders("Tx ID", "Type", "Amount", "Date", "Ref", "Desc", "Balance After");

        for (Transaction t : txs) {
            tf.addRow(
                    t.getTransactionId(),
                    t.getType() == null ? "-" : t.getType().name(),
                    String.format("%.2f", t.getAmount()),
                    t.getTransactionDate() == null ? "-" : t.getTransactionDate().toString(),
                    (t.getReferenceNumber() == null || t.getReferenceNumber().trim().isEmpty()) ? "-" : t.getReferenceNumber(),
                    (t.getDescription() == null || t.getDescription().trim().isEmpty()) ? "-" : t.getDescription(),
                    String.format("%.2f", t.getBalanceAfter())
            );
        }

        tf.print();
    }

    private void handleGenerateClientStatement(long clientId) {
        System.out.println("\n=== CLIENT STATEMENT ===");

        ReportService.ClientStatement statement = reportService.generateClientStatement(clientId);

        System.out.println("Generated: " + statement.generatedDate);
        System.out.println("Client: " + statement.client.getName() + " (ID: " + statement.client.getClientId() + ")");
        System.out.println("Total Debts: " + statement.totalDebts);
        System.out.println("Total Outstanding: " + String.format("%.2f", statement.totalOutstanding));
        System.out.println("Total Loaned: " + String.format("%.2f", statement.totalLoaned));
        System.out.println("Total Paid: " + String.format("%.2f", statement.totalPaid));
        System.out.println("Total Interest: " + String.format("%.2f", statement.totalInterest));
    }

    // ... existing code for handleAddClient/handleUpdateClient/handleDeleteClient/handleExit ...

    private void handleAddClient() {
        System.out.println("\n=== ADD CLIENT ===");

        String name = inputValidator.getValidString("Enter client name: ");
        String contact = inputValidator.getValidString("Enter contact: ");
        String email = inputValidator.getOptionalString("Enter email (optional): ");
        String notes = inputValidator.getOptionalString("Enter notes (optional): ");

        Client created = clientService.createClient(name, contact, email, notes);

        System.out.println("Client created successfully.");
        System.out.println("Client ID: " + created.getClientId());
    }

    private void handleUpdateClient() {
        System.out.println("\n=== UPDATE CLIENT ===");

        long clientId = inputValidator.getValidLong(
                "Enter client ID to update (or 0 to cancel): ", 0, Long.MAX_VALUE);
        if (clientId == 0) {
            return;
        }

        Client existing = clientService.getClient(clientId);

        System.out.println("Updating: " + existing.getName() + " (ID: " + existing.getClientId() + ")");
        System.out.println("Leave a field blank to keep current value.");

        String name = inputValidator.getOptionalString("New name (optional): ");
        String contact = inputValidator.getOptionalString("New contact (optional): ");
        String email = inputValidator.getOptionalString("New email (optional): ");
        String notes = inputValidator.getOptionalString("New notes (optional): ");

        clientService.updateClient(clientId, name, contact, email, notes);

        System.out.println("Client updated successfully.");
    }

    private void handleDeleteClient() {
        System.out.println("\n=== DELETE CLIENT ===");

        long clientId = inputValidator.getValidLong(
                "Enter client ID to delete (or 0 to cancel): ", 0, Long.MAX_VALUE);
        if (clientId == 0) {
            return;
        }

        Client existing = clientService.getClient(clientId);

        System.out.println("You are about to delete:");
        System.out.println("Client: " + existing.getName() + " (ID: " + existing.getClientId() + ")");
        System.out.println("This may fail if the client has active debts.");

        String confirm = inputValidator.getValidString("Type DELETE to confirm: ");
        if (!"DELETE".equalsIgnoreCase(confirm.trim())) {
            System.out.println("Delete cancelled.");
            return;
        }

        clientService.deleteClient(clientId);

        System.out.println("Client deleted successfully.");
    }

    private boolean handleExit() {
        String confirm = inputValidator.getValidString("Are you sure you want to exit? (y/n): ");
        if (confirm.trim().equalsIgnoreCase("y")) {
            return false; // stop the main loop
        }

        System.out.println("Exit cancelled.");
        return true; // keep running
    }

}
