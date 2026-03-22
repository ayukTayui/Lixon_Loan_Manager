package com.ledger.services;

import com.ledger.dao.ClientDAO;
import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.enums.DebtStatus;
import com.ledger.exceptions.ClientNotFoundException;
import com.ledger.exceptions.DatabaseException;
import com.ledger.exceptions.InvalidInputException;
import com.ledger.exceptions.InvalidOperationException;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;
import com.ledger.utils.IdGenerator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for managing debt/loan operations.
 * Contains business logic for debt management.
 */
public class DebtService {
    private static final Logger logger = Logger.getLogger(DebtService.class.getName());
    
    private final DebtDAO debtDAO;
    private final ClientDAO clientDAO;
    private final TransactionDAO transactionDAO;
    private final TransactionService transactionService ;
    /**
     * Constructor initializing DAO dependencies
     */
    public DebtService() {
        this.debtDAO = new DebtDAO();
        this.clientDAO = new ClientDAO();
        this.transactionDAO = new TransactionDAO();
        this.transactionService = new TransactionService(new TransactionDAO(), this.debtDAO);
    }
    
    /**
     * Constructor with dependency injection
     */
    public DebtService(DebtDAO debtDAO, ClientDAO clientDAO, TransactionDAO transactionDAO) {
        this.debtDAO = debtDAO;
        this.clientDAO = clientDAO;
        this.transactionDAO = transactionDAO;
        this.transactionService = new TransactionService(this.transactionDAO, this.debtDAO);
    }
    
    /**
     * Creates a new debt/loan for a client
     */
    public Debt createDebt(long clientId, String description, double principalAmount, 
                          double interestRate, LocalDate dueDate) throws DatabaseException {
        // Validate client exists
        if (!clientDAO.exists(clientId)) {
            throw new ClientNotFoundException(clientId);
        }
        
        // Validate input
        validateDebtInput(principalAmount, interestRate, dueDate);
        
        // Generate unique debt ID
        long debtId = IdGenerator.generateDebtId();
        
        // Create debt object
        Debt debt = new Debt(
            debtId,
            clientId,
            description,
            principalAmount,
            interestRate,
            LocalDate.now()
        );
        
        debt.setCurrentBalance(principalAmount);
        debt.setDueDate(dueDate);
        debt.setStatus(DebtStatus.ACTIVE);
        
        // Save to database
        debtDAO.create(debt);
        
        logger.info("Debt created successfully: ID=" + debtId + ", Client=" + clientId + 
                   ", Amount=" + principalAmount);
        return debt;
    }

    /**
     * Creates a debt shell:
     * - Structural validation only
     * - currentBalance starts at 0.00
     * - No financial logic and no transactions inserted here
     */
    public Debt createDebtShell(long clientId,
                                String description,
                                double interestRate,
                                LocalDate dueDate) throws DatabaseException {
        if (!clientDAO.exists(clientId)) {
            throw new ClientNotFoundException(clientId);
        }

        validateInterestRate(interestRate);

        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new InvalidInputException("due_date", "Due date cannot be in the past");
        }

        long debtId = IdGenerator.generateDebtId();

        Debt debt = new Debt(
                debtId,
                clientId,
                description,
                interestRate,
                LocalDate.now()
        );

        debt.setCurrentBalance(0.0);
        debt.setDueDate(dueDate);
        debt.setStatus(DebtStatus.ACTIVE);

        debtDAO.create(debt);

        logger.info("Debt shell created: ID=" + debtId + ", Client=" + clientId);
        return debt;
    }

    /**
     * Use-case boundary:
     * - Validates principal > 0
     * - Creates shell
     * - Records opening LOAN transaction (ONLY TransactionService mutates balance)
     * - Returns updated debt (with transactions loaded)
     *
     * Note: This is intentionally shaped so a JDBC transaction boundary can be added later
     * around the method body without refactoring business logic.
     */
    public Debt createDebtWithOpeningLoan(long clientId,
                                          String debtDescription,
                                          double interestRate,
                                          LocalDate dueDate,
                                          double principalAmount,
                                          String openingTxDescription
                                          ) throws DatabaseException {

        validateAmount(principalAmount, "principal_amount");
        String openingReferenceNumber = generateReference();

        Debt shell = createDebtShell(clientId, debtDescription, interestRate, dueDate);

        transactionService.recordLoan(
                shell.getDebtId(),
                principalAmount,
                openingTxDescription
        );

        return getDebtWithTransactions(shell.getDebtId());
    }

    /**
     * Previous createDebt API is now incompatible with com.ledger-first.
     * Keep it temporarily for compile compatibility but route to the new use-case.
     */
    @Deprecated
    public Debt createDebtWithPrincipal(long clientId, String description, double principalAmount,
                           double interestRate, LocalDate dueDate) throws DatabaseException {
        return createDebtWithOpeningLoan(
                clientId,
                description,
                interestRate,
                dueDate,
                principalAmount,
                "Opening principal"

        );
    }


    /**
     * Retrieves a debt by ID
     */
    public Debt getDebt(long debtId) throws DatabaseException {
        return debtDAO.findById(debtId);
    }
    
    /**
     * Retrieves a debt with all its transactions loaded
     */
    public Debt getDebtWithTransactions(long debtId) throws DatabaseException {
        Debt debt = getDebt(debtId);
        
        // Load transactions for this debt
        List<Transaction> transactions = transactionDAO.findByDebtId(debtId);
        debt.setTransactions(transactions);
        
        logger.fine("Loaded " + transactions.size() + " transactions for debt: " + debtId);
        return debt;
    }
    
    /**
     * Updates debt information
     */
    public void updateDebt(long debtId, String description, double interestRate, LocalDate dueDate) 
            throws DatabaseException {
        // Verify debt exists
        Debt debt = getDebt(debtId);
        
        // Update fields
        if (description != null && !description.trim().isEmpty()) {
            debt.setDescription(description);
        }
        
        if (interestRate >= 0) {
            validateInterestRate(interestRate);
            debt.setInterestRate(interestRate);
        }
        
        if (dueDate != null) {
            debt.setDueDate(dueDate);
        }
        
        // Save changes
        debtDAO.update(debt);
        
        logger.info("Debt updated successfully: ID=" + debtId);
    }
    
    /**
     * Updates the balance of a debt
     */
    public void updateDebtBalance(long debtId, double newBalance) throws DatabaseException {
        Debt debt = getDebt(debtId);
        
        if (newBalance < 0) {
            throw new InvalidInputException("balance", "Balance cannot be negative");
        }
        
        debt.setCurrentBalance(newBalance);
        
        // Update status based on balance
        if (newBalance == 0) {
            debt.setStatus(DebtStatus.SETTLED);
        } else if (debt.getStatus() == DebtStatus.SETTLED) {
            debt.setStatus(DebtStatus.ACTIVE);
        }
        
        debtDAO.update(debt);
        
        logger.fine("Debt balance updated: ID=" + debtId + ", New Balance=" + newBalance);
    }
    
    /**
     * Marks a debt as settled
     */
    public void settleDebt(long debtId) throws DatabaseException {
        Debt debt = getDebt(debtId);
        
        if (debt.getCurrentBalance() > 0) {
            throw new InvalidOperationException(
                "settle debt",
                "Debt still has outstanding balance of $" + debt.getCurrentBalance()
            );
        }

        debt.setStatus(DebtStatus.SETTLED);
        debtDAO.update(debt);

        logger.info("Debt settled: ID=" + debtId);
    }

    /**
     * Marks a debt as overdue
     */
    public void markDebtAsOverdue(long debtId) throws DatabaseException {
        Debt debt = getDebt(debtId);

        if (debt.getStatus() != DebtStatus.ACTIVE) {
            throw new InvalidOperationException(
                "mark debt as overdue",
                "Debt is not active (current status: " + debt.getStatus() + ")"
            );
        }

        debt.setStatus(DebtStatus.OVERDUE);
        debtDAO.update(debt);

        logger.info("Debt marked as overdue: ID=" + debtId);
    }

    /**
     * Deletes a debt (only if no transactions exist)
     */
    public void deleteDebt(long debtId) throws DatabaseException {
        // Verify debt exists (will throw if not found)
        Debt debt = getDebt(debtId);

        // Check for transactions
        int transactionCount = transactionDAO.getTransactionCount(debtId);

        if (transactionCount > 0) {
            throw new InvalidOperationException(
                "delete debt",
                "Debt has " + transactionCount + " transaction(s). Cannot delete."
            );
        }

        // Perform actual delete
        debtDAO.delete(debtId);

        logger.info("Debt deleted successfully: ID=" + debtId + ", Client=" + debt.getClientId());
    }

    /**
     * Retrieves all debts
     */
    public List<Debt> getAllDebts() throws DatabaseException {
        List<Debt> debts = debtDAO.findAll();
        logger.info("Retrieved " + debts.size() + " debts");
        return debts;
    }
    
    /**
     * Retrieves all debts for a specific client
     */
    public List<Debt> getClientDebts(long clientId) throws DatabaseException {
        // Verify client exists
        if (!clientDAO.exists(clientId)) {
            throw new ClientNotFoundException(clientId);
        }
        
        List<Debt> debts = debtDAO.findByClientId(clientId);
        logger.info("Found " + debts.size() + " debts for client: " + clientId);
        return debts;
    }
    
    /**
     * Retrieves debts by status
     */
    public List<Debt> getDebtsByStatus(DebtStatus status) throws DatabaseException {
        if (status == null) {
            throw new InvalidInputException("Status cannot be null");
        }
        
        return debtDAO.findByStatus(status);
    }
    
    /**
     * Retrieves all active debts
     */
    public List<Debt> getActiveDebts() throws DatabaseException {
        return debtDAO.findActiveDebts();
    }
    
    /**
     * Retrieves all overdue debts
     */
    public List<Debt> getOverdueDebts() throws DatabaseException {
        return debtDAO.findOverdueDebts();
    }
    
    /**
     * Automatically updates status of overdue debts
     */
    public int updateOverdueDebts() throws DatabaseException {
        List<Debt> activeDebts = debtDAO.findByStatus(DebtStatus.ACTIVE);
        LocalDate today = LocalDate.now();
        int updatedCount = 0;
        
        for (Debt debt : activeDebts) {
            if (debt.getDueDate() != null && 
                debt.getDueDate().isBefore(today) && 
                debt.getCurrentBalance() > 0) {
                
                markDebtAsOverdue(debt.getDebtId());
                updatedCount++;
            }
        }
        
        logger.info("Updated " + updatedCount + " debts to overdue status");
        return updatedCount;
    }
    
    /**
     * Gets total outstanding debt across all debts
     */
    public double getTotalOutstandingDebt() throws DatabaseException {
        return debtDAO.getTotalOutstanding();
    }
    
    /**
     * Checks if a debt exists
     */
    public boolean debtExists(long debtId) throws DatabaseException {
        return debtDAO.exists(debtId);
    }
    
    // ========== Validation Methods ==========
    
    /**
     * Validates debt input data
     */
    private void validateDebtInput(double principalAmount, double interestRate, LocalDate dueDate) {
        validateAmount(principalAmount, "Principal amount");
        validateInterestRate(interestRate);
        
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new InvalidInputException("due_date", "Due date cannot be in the past");
        }
    }
    
    /**
     * Validates amount values
     */
    private void validateAmount(double amount, String fieldName) {
        if (amount <= 0) {
            throw new InvalidInputException(fieldName, fieldName + " must be greater than zero");
        }
        
        if (amount > 1_000_000_000) { // 1 billion limit
            throw new InvalidInputException(fieldName, fieldName + " exceeds maximum allowed value");
        }
    }
    
    /**
     * Validates interest rate
     */
    private void validateInterestRate(double interestRate) {
        if (interestRate < 0) {
            throw new InvalidInputException("interest_rate", "Interest rate cannot be negative");
        }
        
        if (interestRate > 1.0) { // 100% limit
            throw new InvalidInputException("interest_rate", 
                "Interest rate cannot exceed 100% (enter as decimal, e.g., 0.05 for 5%)");
        }
    }

    public String generateReference() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return LocalDate.now().format(formatter);
    }
}
