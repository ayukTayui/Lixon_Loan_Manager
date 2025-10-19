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
            int choice;
            try {
                choice = input.nextInt();
                input.nextLine(); // consume newline
            } catch (java.util.InputMismatchException e) {
                logger.warning("Invalid menu input received - not a number");
                System.out.println("❌ Invalid input. Please enter a number from the menu.");
                input.nextLine(); // clear the bad input
                continue; // skip to the next iteration
            }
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
                case 8:
                    applyInterest();
                    break;
                case 9:
                    generateDebtorStatement();
                    break;
                case 10:
                    viewSummaryReport();
                    break;
                case 11:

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
        System.out.println("║  10. View Summary Report               ║");
        System.out.println("║                                        ║");
        System.out.println("║  DATA MANAGEMENT                       ║");
        System.out.println("║ 11. Save Data to File                  ║");
        System.out.println("║ 12. Load Data from File                ║");
        System.out.println("║                                        ║");
        System.out.println("║  0. Exit                               ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.print("Enter your choice: ");
    }


    private static void applyInterest() {
    logger.info("Applying interest");
    System.out.println("\n=== APPLY INTEREST ===");
    System.out.println("1. Apply to specific debtor");
    System.out.println("2. Apply to all debtors");
    System.out.print("Enter choice: ");
    
    int choice;
    try {
        choice = input.nextInt();
        input.nextLine();
    } catch (java.util.InputMismatchException e) {
        System.out.println("❌ Invalid input. Please enter 1 or 2.");
        input.nextLine();
        return;
    }
    
    System.out.print("Enter period (number of months): ");
    if (!input.hasNextInt()) {
        System.out.println("❌ Invalid input. Please enter a valid number.");
        input.nextLine();
        return;
    }
    int period = input.nextInt();
    input.nextLine();
    
    if (period <= 0) {
        System.out.println("❌ Period must be greater than 0.");
        return;
    }
    
    try {
        if (choice == 1) {
            System.out.print("Enter debtor ID: ");
            if (!input.hasNextLong()) {
                System.out.println("❌ Invalid input. Please enter a valid debtor ID.");
                input.nextLine();
                return;
            }
            long debtorId = input.nextLong();
            input.nextLine();
            
            ledgerService.applyInterest(debtorId, period);
            System.out.println("✓ Interest applied successfully to debtor " + debtorId);
            logger.info("Interest applied to debtor: " + debtorId + " for " + period + " periods");
            
        } else if (choice == 2) {
            ledgerService.applyInterestToAll(period);
            System.out.println("✓ Interest applied successfully to all debtors with outstanding debt");
            logger.info("Interest applied to all debtors for " + period + " periods");
            
        } else {
            System.out.println("❌ Invalid choice. Please enter 1 or 2.");
        }
    } catch (IllegalArgumentException e) {
        logger.warning("Interest application failed: " + e.getMessage());
        System.out.println("❌ Error: " + e.getMessage());
    }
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
        
    // Check if a debtor exists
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
        
    }  catch (IllegalArgumentException e) {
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

        try {
            ledgerService.deleteTransaction(transactionId);
            logger.info("Transaction deleted successfully: " + transactionId);
            System.out.println("✓ Transaction deleted successfully!");
        } catch (IllegalArgumentException e) {
            logger.warning("Transaction deletion failed: " + transactionId);
            System.out.println("❌ Error: " + e.getMessage());
        } catch (Exception e) {
            logger.severe("Unexpected error during transaction deletion: " + e.getMessage());
            System.out.println("❌ An unexpected error occurred. Please try again.");
        }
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
/**
     * Generates and displays a detailed account statement for a specific debtor.
     * Prompts for debtor ID, then shows account info, transaction history with
     * running balance, financial summary, and account status.
*/
private static void generateDebtorStatement() {
    logger.info("Generating debtor statement");
    System.out.println("Enter debtor ID: ");
    if (!input.hasNextLong()) {
        logger.warning("Invalid debtor ID input received");
        System.out.println("❌ Error: Invalid input. Please enter a valid numeric debtor ID.");
        input.nextLine();
        return;
    }
    long debtorId = input.nextLong();
    input.nextLine();

    try {
        Debtor debtor = ledgerService.findDebtorById(debtorId);
        List<Transaction> transactions = debtor.getTransactions();
        
        // Calculate totals
        float totalLoans = 0f;
        float totalPayments = 0f;
        float totalInterest = 0f;
        
        for (Transaction t : transactions) {
            String type = t.getTransactionType().toLowerCase();
            if (type.equals("loan")) {
                totalLoans += t.getAmount();
            } else if (type.equals("payment")) {
                totalPayments += t.getAmount();
            } else if (type.equals("interest")) {
                totalInterest += t.getAmount();
            }
        }
        
        // Print statement header
        System.out.println("\n╔════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                          DEBTOR ACCOUNT STATEMENT                              ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════════════════╝");
        
        System.out.println("\n┌─── ACCOUNT INFORMATION ────────────────────────────────────────────────────────┐");
        System.out.printf("│ Debtor ID      : %-62d │%n", debtor.getDebtorId());
        System.out.printf("│ Name           : %-62s │%n", 
            debtor.getName() != null ? debtor.getName() : "N/A");
        System.out.printf("│ Contact        : %-62s │%n", 
            debtor.getContact() != null ? debtor.getContact() : "N/A");
        System.out.printf("│ Interest Rate  : %.2f%% per period%52s │%n", 
            debtor.getInterestRate() * 100, "");
        System.out.printf("│ Statement Date : %-62s │%n", 
            java.time.LocalDate.now().toString());
        System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
        
        // Print transaction history
        System.out.println("\n┌─── TRANSACTION HISTORY ────────────────────────────────────────────────────────┐");
        
        if (transactions.isEmpty()) {
            System.out.println("│ No transactions found.                                                         │");
        } else {
            System.out.println("│                                                                                │");
            System.out.println("│  Date         Transaction ID      Type           Amount         Balance       │");
            System.out.println("│  ──────────── ──────────────────  ────────────  ───────────    ────────────   │");
            
            float runningBalance = 0f;
            for (Transaction t : transactions) {
                String type = t.getTransactionType();
                float amount = t.getAmount();
                
                // Update running balance
                if (type.equalsIgnoreCase("loan") || type.equalsIgnoreCase("interest")) {
                    runningBalance += amount;
                } else if (type.equalsIgnoreCase("payment")) {
                    runningBalance -= amount;
                }
                
                System.out.printf("│  %-12s %-18d  %-12s  %10.2f    %11.2f   │%n",
                    t.getTransactionDate().toString(),
                    t.getTransactionId(),
                    type,
                    amount,
                    runningBalance);
            }
        }
        
        System.out.println("│                                                                                │");
        System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
        
        // Print summary
        System.out.println("\n┌─── ACCOUNT SUMMARY ────────────────────────────────────────────────────────────┐");
        System.out.printf("│ Total Loans                : %10.2f                                       │%n", totalLoans);
        System.out.printf("│ Total Interest Charged     : %10.2f                                       │%n", totalInterest);
        System.out.printf("│ Total Payments Received    : %10.2f                                       │%n", totalPayments);
        System.out.println("│                              ──────────                                         │");
        System.out.printf("│ CURRENT BALANCE            : %10.2f                                       │%n", debtor.getDebtAmount());
        System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
        
        // Print status
        if (debtor.getDebtAmount() > 0) {
            System.out.println("\n⚠️  OUTSTANDING BALANCE: Payment required");
        } else if (debtor.getDebtAmount() == 0) {
            System.out.println("\n✅ ACCOUNT SETTLED: No outstanding balance");
        } else {
            System.out.println("\n💰 CREDIT BALANCE: Overpayment of $" + 
                Math.abs(debtor.getDebtAmount()));
        }
        
        logger.info("Statement generated for debtor: " + debtorId);
        
    } catch (IllegalArgumentException e) {
        logger.warning("Debtor not found: " + debtorId);
        System.out.println("❌ Error: " + e.getMessage());
    }
}

    /**
     * Generates and displays a comprehensive business summary report.
     * This report provides a bird's-eye view of the entire lending business including
     * - Business overview (total debtors, active accounts, transaction count)
     * - Financial summary (loans given, payments received, interest earned, outstanding debt)
     * - Performance indicators (net position, profit/loss status, collection rate)
     * - Top debtors ranked by outstanding balance
     * The report uses formatted tables with borders for professional presentation.
     * Logs the report generation to the application log file.
     */
private static void viewSummaryReport() {
    logger.info("Generating summary report");
    
    List<Debtor> allDebtors = ledgerService.getAllDebtors();
    List<Transaction> allTransactions = ledgerService.getAllTransactions();
    
    if (allDebtors.isEmpty()) {
        System.out.println("\n*** No data available to generate report ***");
        return;
    }
    
    // Calculate totals
    float totalOutstandingDebt = 0f;
    float totalLoansGiven = 0f;
    float totalPaymentsReceived = 0f;
    float totalInterestEarned = 0f;
    int debtorsWithDebt = 0;
    
    for (Debtor debtor : allDebtors) {
        totalOutstandingDebt += debtor.getDebtAmount();
        if (debtor.getDebtAmount() > 0) {
            debtorsWithDebt++;
        }
    }
    
    for (Transaction t : allTransactions) {
        String type = t.getTransactionType().toLowerCase();
        if (type.equals("loan")) {
            totalLoansGiven += t.getAmount();
        } else if (type.equals("payment")) {
            totalPaymentsReceived += t.getAmount();
        } else if (type.equals("interest")) {
            totalInterestEarned += t.getAmount();
        }
    }
    
    // Print report header
    System.out.println("\n╔════════════════════════════════════════════════════════════════════════════════╗");
    System.out.println("║                           BUSINESS SUMMARY REPORT                              ║");
    System.out.println("╚════════════════════════════════════════════════════════════════════════════════╝");
    
    System.out.printf("\n📅 Report Date: %s%n", java.time.LocalDate.now().toString());
    System.out.printf("⏰ Report Time: %s%n", java.time.LocalTime.now().format(
        java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
    
    // Print overview
    System.out.println("\n┌─── BUSINESS OVERVIEW ──────────────────────────────────────────────────────────┐");
    System.out.printf("│ Total Debtors              : %-47d │%n", allDebtors.size());
    System.out.printf("│ Debtors with Outstanding   : %-47d │%n", debtorsWithDebt);
    System.out.printf("│ Total Transactions         : %-47d │%n", allTransactions.size());
    System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
    
    // Print financial summary
    System.out.println("\n┌─── FINANCIAL SUMMARY ──────────────────────────────────────────────────────────┐");
    System.out.printf("│ 💰 Total Loans Given           : $%10.2f                                  │%n", totalLoansGiven);
    System.out.printf("│ 💵 Total Payments Received     : $%10.2f                                  │%n", totalPaymentsReceived);
    System.out.printf("│ 📈 Total Interest Earned       : $%10.2f                                  │%n", totalInterestEarned);
    System.out.println("│                                  ──────────                                     │");
    System.out.printf("│ 🔴 TOTAL OUTSTANDING DEBT      : $%10.2f                                  │%n", totalOutstandingDebt);
    System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
    
    // Calculate and show profit/loss indicators
    float totalRevenue = totalPaymentsReceived + totalInterestEarned;
    float netPosition = totalRevenue - totalLoansGiven;
    
    System.out.println("\n┌─── PERFORMANCE INDICATORS ─────────────────────────────────────────────────────┐");
    System.out.printf("│ Total Revenue (Payments + Interest) : $%10.2f                            │%n", totalRevenue);
    System.out.printf("│ Net Position (Revenue - Loans)      : $%10.2f ", netPosition);
    if (netPosition >= 0) {
        System.out.println("✅ Profit          │");
    } else {
        System.out.println("⚠️  Loss           │");
    }
    
    if (totalLoansGiven > 0) {
        float collectionRate = (totalPaymentsReceived / totalLoansGiven) * 100;
        System.out.printf("│ Collection Rate                      : %10.2f%%                          │%n", collectionRate);
    }
    
    System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
    
    // Show top debtors (those with highest outstanding balance)
    System.out.println("\n┌─── TOP DEBTORS BY OUTSTANDING BALANCE ─────────────────────────────────────────┐");
    
    List<Debtor> debtorsWithBalance = new ArrayList<>();
    for (Debtor d : allDebtors) {
        if (d.getDebtAmount() > 0) {
            debtorsWithBalance.add(d);
        }
    }
    
    if (debtorsWithBalance.isEmpty()) {
        System.out.println("│ ✅ No outstanding debts - All accounts settled!                                │");
    } else {
        // Sort by debt amount (descending)
        debtorsWithBalance.sort((d1, d2) -> Float.compare(d2.getDebtAmount(), d1.getDebtAmount()));
        
        System.out.println("│                                                                                │");
        System.out.println("│  Rank  Debtor ID        Name                    Balance      Interest Rate    │");
        System.out.println("│  ────  ──────────────   ─────────────────────  ──────────    ──────────────   │");
        
        int rank = 1;
        int maxDisplay = Math.min(5, debtorsWithBalance.size()); // Show top 5
        
        for (int i = 0; i < maxDisplay; i++) {
            Debtor d = debtorsWithBalance.get(i);
            String name = d.getName() != null ? d.getName() : "N/A";
            if (name.length() > 20) {
                name = name.substring(0, 17) + "...";
            }
            
            System.out.printf("│  %-5d %-14d  %-22s $%9.2f    %6.2f%%         │%n",
                rank++,
                d.getDebtorId(),
                name,
                d.getDebtAmount(),
                d.getInterestRate() * 100);
        }
        
        if (debtorsWithBalance.size() > 5) {
            System.out.printf("│                                                                                │%n");
            System.out.printf("│  ... and %d more debtor(s) with outstanding balance                           │%n", 
                debtorsWithBalance.size() - 5);
        }
    }
    
    System.out.println("│                                                                                │");
    System.out.println("└────────────────────────────────────────────────────────────────────────────────┘");
    
    logger.info("Summary report generated successfully");
}

    private static String truncate(String str) {
        if (str == null) return "";
        return str.length() > 28 ? str.substring(0, 28 - 3) + "..." : str;
    }

}
