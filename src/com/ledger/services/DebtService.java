package com.ledger.services;

import com.ledger.dao.ClientDAO;
import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.enums.DebtStatus;
import com.ledger.exceptions.*;
import com.ledger.models.Client;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;
import com.ledger.utils.IdGenerator;

import java.time.LocalDate;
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
    
    /**
     * Constructor initializing DAO dependencies
     */
    public DebtService() {
        this.debtDAO = new DebtDAO();
        this.clientDAO = new ClientDAO();
        this.transactionDAO = new TransactionDAO();
    }
    
    /**
     * Constructor with dependency injection
     */
    public DebtService(DebtDAO debtDAO, ClientDAO clientDAO, TransactionDAO transactionDAO) {
        this.debtDAO = debtDAO;
        this.clientDAO = clientDAO;
        this.transactionDAO = transactionDAO;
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
     * Retrieves a debt by ID
     */
    public Debt getDebt(long debtId) throws DatabaseException {
        return debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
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
        debtDAO.updateStatus(debtId, DebtStatus.SETTLED);
        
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
        debtDAO.updateStatus(debtId, DebtStatus.OVERDUE);
        
        logger.info("Debt marked as overdue: ID=" + debtId);
    }
    
    /**
     * Deletes a debt (only if no transactions exist)
     */
    public void deleteDebt(long debtId) throws DatabaseException {
        // Verify debt exists
        Debt debt = getDebt(debtId);
        
        // Check for transactions
        int transactionCount = transactionDAO.getTransactionCount(debtId);
        
        if (transactionCount > 0) {
            throw new InvalidOperationException(
                "delete debt",
                "Debt has " + transactionCount + " transaction(s). Cannot delete."
            );
        }
        
        // Delete debt
        boolean deleted = debtDAO.delete(debtId);
        
        if (deleted) {
            logger.info("Debt deleted successfully: ID=" + debtId);
        } else {
            throw new DebtNotFoundException(debtId);
        }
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
}
