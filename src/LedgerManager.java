import com.ledger.entities.Debtor;
import com.ledger.entities.Ledger;
import com.ledger.entities.Transaction;
import com.ledger.services.LedgerService;
import com.ledger.services.LoggerConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.logging.Logger;

public class LedgerManager {
    private static final Logger logger = LoggerConfig.setupLogger(LedgerManager.class.getName());
    private static LedgerService ledgerService;
    private static Scanner input;

    public static void main(String[] args) {
        Ledger ledger = new Ledger();
        ledgerService = new LedgerService(ledger);
        input = new Scanner(System.in);

        logger.info("Application started");
        System.out.println("Welcome to Ledger Manager Application");

        while(true){
            displayMenu();
            int choice = input.nextInt();
            input.nextLine();

            logger.fine("User selected menu option: " + choice);

            switch(choice){
                /* Transaction Management */
                case 1:
                    addTransaction();
                    break;
                case 2:
                    getTransactionById();
                    break;
                case 3:
                    deleteTransaction();
                    break;
                case 4:
                    viewAllTransactions();
                    break;
                case 5:
                    /* Debtor Management */
                    viewDebtorProfile();
                break;
                case 6:
                    updateDebtor();
                    break;
                case 7:
                    viewAllDebtors();
                    break;
                case 0:
                    logger.info("Application shutting down");
                    System.out.println("Thank you for using Debtors Ledger Application. Goodbye!");
                    System.exit(0);
                default:
                    logger.warning("Invalid menu option selected: " + choice);
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
    }

    //
    private static void displayMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║     LEDGER MANAGEMENT SYSTEM v1.0      ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║  TRANSACTION MANAGEMENT                ║");
        System.out.println("║  1. Add Transaction                    ║");
        System.out.println("║  2. View By Transaction ID             ║");
        System.out.println("║  3. Delete Transaction                 ║");
        System.out.println("║  4. View Transaction History           ║");
        System.out.println("║                                        ║");
        System.out.println("║  DEBTOR MANAGEMENT                     ║");
        System.out.println("║  5. View Debtor Profile                ║");
        System.out.println("║  6. Update Debtor Information          ║");
        System.out.println("║  7. List All Debtors                   ║");
        System.out.println("║                                        ║");
        System.out.println("║  INTEREST & REPORTS                    ║");
        System.out.println("║  8. Apply Interest                     ║");
        System.out.println("║  9. Generate Debtor Statement          ║");
        System.out.println("║  10.View Summary Report                ║");
        System.out.println("║                                        ║");
        System.out.println("║  DATA MANAGEMENT                       ║");
        System.out.println("║ 11. Save Data to File                  ║");
        System.out.println("║ 12. Load Data from File                ║");
        System.out.println("║                                        ║");
        System.out.println("║  0. Exit                               ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.print("Enter your choice: ");
    }


    private static void updateDebtor() {
        logger.info("Updating debtor information");
        System.out.println("Enter debtor id: ");
        if (!input.hasNextLong()) {
            logger.warning("Invalid debtor ID input received");
            System.out.println("Error: Invalid input. Please enter a valid numeric debtor ID.");
            input.nextLine();
            return;
        }
        long debtorId = input.nextLong();
        input.nextLine();
        
    // Check if debtor exists
    try {
        Debtor debtor = ledgerService.findDebtorById(debtorId);
        
        // Display current information
        System.out.println("\nCurrent Information:");
        System.out.printf("Name: %s | Contact: %s | Interest Rate: %.2f%%%n",
                debtor.getName() != null ? debtor.getName() : "N/A",
                debtor.getContact() != null ? debtor.getContact() : "N/A",
                debtor.getInterestRate() * 100);
        
        // Get new values (allow empty input to keep current values)
        System.out.println("\nEnter new name (or press Enter to keep current): ");
        String name = input.nextLine().trim();
        
        System.out.println("Enter new contact (or press Enter to keep current): ");
        String contact = input.nextLine().trim();
        
        System.out.println("Enter new interest rate (e.g., 0.05 for 5%, or -1 to keep current): ");
        float interestRate = -1;
        if (input.hasNextFloat()) {
            interestRate = input.nextFloat();
            input.nextLine();
        } else {
            input.nextLine();
        }
        
        // Call service with collected data
        ledgerService.updateDebtor(debtorId, name, contact, interestRate);
        System.out.println("✓ Debtor information updated successfully!");
        
    } catch (IllegalArgumentException e) {
        logger.warning("Debtor not found: " + debtorId);
        System.out.println("Error: " + e.getMessage());
    }
}

//
private static void addTransaction(){
        logger.info("Starting add transaction process");

        System.out.println("Enter debtor id: ");
        if (!input.hasNextLong()) {
            logger.warning("Invalid debtor ID input received");
            System.out.println("Error: Invalid input. Please enter a valid numeric debtor ID.");
            input.nextLine();
            return;
        }
        long debtorId = input.nextLong();
        input.nextLine();
    
    String name = "";
    String contact = "";
    float interestRate = 0.0f;
    
    // Check if a debtor exists
    if (!ledgerService.debtorExists(debtorId)) {
        // New debtor - collect debtor information
        System.out.println("Creating new debtor with ID " + debtorId);
        
        System.out.println("Enter interest rate (e.g., 0.05 for 5% annual): ");
        if (!input.hasNextFloat()) {
            logger.warning("Invalid interest rate input received");
            System.out.println("Error: Invalid input. Please enter a valid numeric interest rate.");
            input.nextLine();
            return;
        }
        interestRate = input.nextFloat();
        input.nextLine();
        
        if (interestRate < 0) {
            System.out.println("Error: Interest rate cannot be negative.");
            return;
        }
        
        System.out.println("Enter debtor name: ");
        name = input.nextLine();
        
        System.out.println("Enter debtor contact: ");
        contact = input.nextLine();
    }
    
    // Collect transaction details (for both new and existing debtors)
    System.out.println("Enter transaction amount: ");
    if (!input.hasNextFloat()) {
        logger.warning("Invalid transaction amount input received");
        System.out.println("Error: Invalid input. Please enter a valid numeric amount.");
        input.nextLine();
        return;
    }
    float amount = input.nextFloat();
    input.nextLine();
    
    if (amount <= 0) {
        System.out.println("Error: Transaction amount must be positive.");
        return;
    }
    
    System.out.println("Enter transaction type ([loan/payment]): ");
    String transactionType = input.nextLine().trim();
    
    if (!transactionType.equalsIgnoreCase("loan") && 
        !transactionType.equalsIgnoreCase("payment")) {
        System.out.println("Error: Transaction type must be either 'loan' or 'payment'.");
        return;
    }
    
    // Business logic handled by service
    ledgerService.addTransaction(debtorId, name, contact, amount, transactionType, interestRate);

    System.out.println("✓ Transaction added successfully!");
}

//
private static void getTransactionById() {
    logger.info("Getting transaction by ID");
    System.out.println("Enter transaction id: ");
    if (!input.hasNextLong()) {
        logger.warning("Invalid transaction ID input received");
        System.out.println("Error: Invalid input. Please enter a valid numeric transaction ID.");
        input.nextLine();
        return;
    }
    long transactionId = input.nextLong();
    input.nextLine();
    
    Optional<Transaction> transactionOpt = ledgerService.getTransactionById(transactionId);

    if (transactionOpt.isEmpty()) {
        logger.warning("Transaction not found with ID: " + transactionId);
        System.out.println("Error: Transaction with ID " + transactionId + " not found.");
        return;
    }
    
    Transaction transaction = transactionOpt.get();
    System.out.println("\n╔═══════════════════════════════════════════════════════════════════════════════════════════════╗");
    System.out.println("║                                  TRANSACTION DETAILS                                          ║");
    System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════════════════╝");
    
    System.out.println("\n┌────────────────┬──────────────┬──────────────┬──────────────┬──────────────────────────────┐");
    System.out.println("│ Transaction ID │  Debtor ID   │     Date     │    Amount    │            Type              │");
    System.out.println("├────────────────┼──────────────┼──────────────┼──────────────┼──────────────────────────────┤");
    
    String dateStr = transaction.getTransactionDate() != null 
        ? transaction.getTransactionDate().toString() 
        : "N/A";
    String typeStr = transaction.getTransactionType() != null 
        ? transaction.getTransactionType() 
        : "Unknown";
    
    System.out.printf("│ %-14d │ %-12d │ %-12s │ %12.2f │ %-28s │%n",
            transaction.getTransactionId(),
            transaction.getDebtorId(),
            dateStr,
            transaction.getAmount(),
            truncate(typeStr));
    
    System.out.println("└────────────────┴──────────────┴──────────────┴──────────────┴──────────────────────────────┘");

    }

    //
    private static void deleteTransaction() {
        logger.info("Deleting transaction by ID");
        System.out.println("Enter transaction id: ");
        if (!input.hasNextLong()) {
            logger.warning("Invalid transaction ID input received");
            System.out.println("Error: Invalid input. Please enter a valid numeric transaction ID.");
            input.nextLine();
            return;
        }
        long transactionId = input.nextLong();
        input.nextLine();
        ledgerService.deleteTransaction(transactionId);
    }

    //
    private static void viewAllTransactions() {
        logger.info("Viewing all transactions");

        List<Transaction> transactions = ledgerService.getAllTransactions();

        if (transactions.isEmpty()) {
            System.out.println("\n*** No transactions found ***");
            return;
        }

        System.out.println("\n╔═══════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                  ALL TRANSACTIONS                                             ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════════════════╝");

        System.out.println("\n┌────────────────┬──────────────┬──────────────┬──────────────┬──────────────────────────────┐");
        System.out.println("│ Transaction ID │  Debtor ID   │     Date     │    Amount    │            Type              │");
        System.out.println("├────────────────┼──────────────┼──────────────┼──────────────┼──────────────────────────────┤");

        float totalAmount = 0f;
        for (Transaction transaction : transactions) {
            System.out.printf("│ %-14d │ %-12d │ %-12s │ %12.2f │ %-28s │%n",
                    transaction.getTransactionId(),
                    transaction.getDebtorId(),
                    transaction.getTransactionDate().toString(),
                    transaction.getAmount(),
                    truncate(transaction.getTransactionType()));
            totalAmount += transaction.getAmount();
        }

        System.out.println("└────────────────┴──────────────┴──────────────┴──────────────┴──────────────────────────────┘");

        System.out.println("\n┌───────────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.printf("│ Total Transactions: %d │ Total Amount: $%.2f                                            │%n",
                transactions.size(),
                totalAmount);
        System.out.println("└───────────────────────────────────────────────────────────────────────────────────────────────┘");
    }

    //
    private static void viewDebtorProfile() {
        logger.info("Finding transactions by debtor ID");

        System.out.println("Enter debtor id: ");
        if (!input.hasNextLong()) {
            logger.warning("Invalid debtor ID input in search");
            System.out.println("Error: Invalid input. Please enter a valid numeric debtor ID.");
            input.nextLine();
            return;
        }

        long debtorId = input.nextLong();
        input.nextLine();

        try {
            Debtor debtor = ledgerService.findDebtorById(debtorId);
            logger.fine("Found debtor: " + debtorId);

            System.out.println("\n=== DEBTOR INFORMATION ===");
            System.out.printf("ID: %d | Name: %s | Contact: %s | Debt: $%.2f%n",
                    debtor.getDebtorId(),
                    debtor.getName() != null ? debtor.getName() : "N/A",
                    debtor.getContact() != null ? debtor.getContact() : "N/A",
                    debtor.getDebtAmount());

            List<Transaction> transactions = debtor.getTransactions();
            System.out.println("\n=== TRANSACTIONS ===");

            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
            } else {
                for (Transaction t : transactions) {
                    System.out.printf("ID: %d | Date: %s | Amount: $%.2f | Type: %s%n",
                            t.getTransactionId(),
                            t.getTransactionDate(),
                            t.getAmount(),
                            t.getTransactionType());
                }
                System.out.printf("\nTotal: %d transactions%n", transactions.size());
            }

        } catch (IllegalArgumentException e) {
            logger.warning("Debtor not found: " + debtorId);
            System.out.println("Error: " + e.getMessage());

        }
    }

    //
    public static void viewAllDebtors() {
    logger.info("Viewing all debtors");
    List<Debtor> debtors = ledgerService.getAllDebtors();
    
    if (debtors.isEmpty()){
        logger.info("Debtors List Is Empty");
        System.out.println("No debtors found.");
    }
    else{
        System.out.println("\n╔═══════════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                     ALL DEBTORS                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════════════════════════════╝");
        
        for (Debtor debtor : debtors) {
            System.out.printf("\nID: %d | Name: %s | Contact: %s | Debt: $%.2f%n",
                    debtor.getDebtorId(),
                    debtor.getName() != null ? debtor.getName() : "N/A",
                    debtor.getContact() != null ? debtor.getContact() : "N/A",
                    debtor.getDebtAmount());
            
            List<Transaction> debtorTransactions = debtor.getTransactions();
            if (debtorTransactions != null && !debtorTransactions.isEmpty()) {
                System.out.println("  Transactions:");
                for (Transaction t : debtorTransactions) {
                    System.out.printf("    ID: %d | Date: %s | Amount: $%.2f | Type: %s%n",
                            t.getTransactionId(),
                            t.getTransactionDate(),
                            t.getAmount(),
                            t.getTransactionType() != null ? t.getTransactionType() : "N/A");
                }
            } else {
                System.out.println("  No transactions");
            }
        }
    }
}

    private static String truncate(String str) {
        if (str == null) return "";
        return str.length() > 28 ? str.substring(0, 28 - 3) + "..." : str;
    }


}
