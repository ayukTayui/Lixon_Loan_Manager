package com.ledger.services;

import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.enums.TransactionType;
import com.ledger.exceptions.*;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;
import com.ledger.utils.IdGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for managing transaction operations.
 * Contains business logic for recording payments, loans, and other transactions.
 */
public class TransactionService {
    private static final Logger logger = Logger.getLogger(TransactionService.class.getName());
    
    private final TransactionDAO transactionDAO;
    private final DebtDAO debtDAO;
    
    /**
     * Constructor initializing DAO dependencies
     */
    public TransactionService() {
        this.transactionDAO = new TransactionDAO();
        this.debtDAO = new DebtDAO();
    }
    
    /**
     * Constructor with dependency injection
     */
    public TransactionService(TransactionDAO transactionDAO, DebtDAO debtDAO) {
        this.transactionDAO = transactionDAO;
        this.debtDAO = debtDAO;
    }
    
    /**
     * Records a payment against a debt
     */
    public Transaction recordPayment(long debtId, double amount, String description, 
                                    String referenceNumber) throws DatabaseException {
        // Validate debt exists
        Debt debt = debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
        
        // Validate amount
        validateAmount(amount);
        
        // Check if payment exceeds debt balance
        if (amount > debt.getCurrentBalance()) {
            throw new InvalidOperationException(
                "record payment",
                String.format("Payment amount ($%.2f) exceeds debt balance ($%.2f)", 
                            amount, debt.getCurrentBalance())
            );
        }
        
        // Calculate new balance
        double newBalance = debt.getCurrentBalance() - amount;
        
        // Create transaction
        Transaction transaction = createTransaction(
            debtId,
            TransactionType.PAYMENT,
            amount,
            description,
            referenceNumber,
            newBalance
        );
        
        // Save transaction
        transactionDAO.create(transaction);
        
        // Update debt balance
        debtDAO.updateBalance(debtId, newBalance);
        
        logger.info(String.format("Payment recorded: Debt=%d, Amount=%.2f, New Balance=%.2f",
                                debtId, amount, newBalance));
        
        return transaction;
    }
    
    /**
     * Disburses a new loan (adds to debt balance)
     */
    public Transaction disburseLoan(long debtId, double amount, String description, 
                                   String referenceNumber) throws DatabaseException {
        // Validate debt exists
        Debt debt = debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
        
        // Validate amount
        validateAmount(amount);
        
        // Calculate new balance
        double newBalance = debt.getCurrentBalance() + amount;
        
        // Create transaction
        Transaction transaction = createTransaction(
            debtId,
            TransactionType.LOAN,
            amount,
            description,
            referenceNumber,
            newBalance
        );
        
        // Save transaction
        transactionDAO.create(transaction);
        
        // Update debt balance
        debtDAO.updateBalance(debtId, newBalance);
        
        logger.info(String.format("Loan disbursed: Debt=%d, Amount=%.2f, New Balance=%.2f",
                                debtId, amount, newBalance));
        
        return transaction;
    }
    
    /**
     * Records an interest charge
     */
    public Transaction recordInterest(long debtId, double amount, String description) 
            throws DatabaseException {
        // Validate debt exists
        Debt debt = debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
        
        // Validate amount
        validateAmount(amount);
        
        // Calculate new balance
        double newBalance = debt.getCurrentBalance() + amount;
        
        // Create transaction
        Transaction transaction = createTransaction(
            debtId,
            TransactionType.INTEREST,
            amount,
            description,
            null,
            newBalance
        );
        
        // Save transaction
        transactionDAO.create(transaction);
        
        // Update debt balance
        debtDAO.updateBalance(debtId, newBalance);
        
        logger.info(String.format("Interest recorded: Debt=%d, Amount=%.2f, New Balance=%.2f",
                                debtId, amount, newBalance));
        
        return transaction;
    }
    
    /**
     * Records a balance adjustment
     */
    public Transaction recordAdjustment(long debtId, double amount, String description, 
                                       boolean isIncrease) throws DatabaseException {
        // Validate debt exists
        Debt debt = debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
        
        // Validate amount
        validateAmount(Math.abs(amount));
        
        // Calculate new balance
        double newBalance = isIncrease ? 
            debt.getCurrentBalance() + amount : 
            debt.getCurrentBalance() - amount;
        
        if (newBalance < 0) {
            throw new InvalidOperationException(
                "record adjustment",
                "Adjustment would result in negative balance"
            );
        }
        
        // Create transaction
        Transaction transaction = createTransaction(
            debtId,
            TransactionType.ADJUSTMENT,
            amount,
            description,
            null,
            newBalance
        );
        
        // Save transaction
        transactionDAO.create(transaction);
        
        // Update debt balance
        debtDAO.updateBalance(debtId, newBalance);
        
        logger.info(String.format("Adjustment recorded: Debt=%d, Amount=%.2f, New Balance=%.2f",
                                debtId, amount, newBalance));
        
        return transaction;
    }
    
    /**
     * Retrieves a transaction by ID
     */
    public Transaction getTransaction(long transactionId) throws DatabaseException {
        return transactionDAO.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
    }
    
    /**
     * Retrieves all transactions
     */
    public List<Transaction> getAllTransactions() throws DatabaseException {
        List<Transaction> transactions = transactionDAO.findAll();
        logger.info("Retrieved " + transactions.size() + " transactions");
        return transactions;
    }
    
    /**
     * Retrieves all transactions for a specific debt
     */
    public List<Transaction> getDebtTransactions(long debtId) throws DatabaseException {
        // Verify debt exists
        if (!debtDAO.exists(debtId)) {
            throw new DebtNotFoundException(debtId);
        }
        
        List<Transaction> transactions = transactionDAO.findByDebtId(debtId);
        logger.info("Found " + transactions.size() + " transactions for debt: " + debtId);
        return transactions;
    }
    
    /**
     * Retrieves transactions by type
     */
    public List<Transaction> getTransactionsByType(TransactionType type) throws DatabaseException {
        if (type == null) {
            throw new InvalidInputException("Transaction type cannot be null");
        }
        
        return transactionDAO.findByType(type);
    }
    
    /**
     * Retrieves transactions within a date range
     */
    public List<Transaction> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) 
            throws DatabaseException {
        if (startDate == null || endDate == null) {
            throw new InvalidInputException("Date range cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new InvalidInputException("Start date must be before or equal to end date");
        }
        
        return transactionDAO.findByDateRange(startDate, endDate);
    }
    
    /**
     * Updates transaction description and reference
     */
    public void updateTransaction(long transactionId, String description, String referenceNumber) 
            throws DatabaseException {
        Transaction transaction = getTransaction(transactionId);
        
        if (description != null && !description.trim().isEmpty()) {
            transaction.setDescription(description);
        }
        
        if (referenceNumber != null && !referenceNumber.trim().isEmpty()) {
            transaction.setReferenceNumber(referenceNumber);
        }
        
        transactionDAO.update(transaction);
        
        logger.info("Transaction updated: ID=" + transactionId);
    }
    
    /**
     * Deletes a transaction and recalculates debt balance
     * WARNING: This is a dangerous operation and should be restricted
     */
    public void deleteTransaction(long transactionId) throws DatabaseException {
        Transaction transaction = getTransaction(transactionId);
        long debtId = transaction.getDebtId();
        
        // Get debt
        Debt debt = debtDAO.findById(debtId)
                .orElseThrow(() -> new DebtNotFoundException(debtId));
        
        // Calculate balance adjustment
        double balanceAdjustment = 0;
        if (transaction.getType().increasesBalance()) {
            balanceAdjustment = -transaction.getAmount(); // Remove from balance
        } else {
            balanceAdjustment = transaction.getAmount(); // Add back to balance
        }
        
        double newBalance = debt.getCurrentBalance() + balanceAdjustment;
        
        if (newBalance < 0) {
            throw new InvalidOperationException(
                "delete transaction",
                "Deletion would result in negative debt balance"
            );
        }
        
        // Delete transaction
        boolean deleted = transactionDAO.delete(transactionId);
        
        if (deleted) {
            // Update debt balance
            debtDAO.updateBalance(debtId, newBalance);
            
            logger.warning("Transaction deleted: ID=" + transactionId + 
                         ", Debt balance adjusted to: " + newBalance);
        } else {
            throw new TransactionNotFoundException(transactionId);
        }
    }
    
    /**
     * Gets total amount for a specific transaction type and debt
     */
    public double getTotalAmountByType(long debtId, TransactionType type) throws DatabaseException {
        return transactionDAO.getTotalAmountByType(debtId, type);
    }
    
    /**
     * Gets transaction count for a debt
     */
    public int getTransactionCount(long debtId) throws DatabaseException {
        return transactionDAO.getTransactionCount(debtId);
    }
    
    /**
     * Calculates total payments made on a debt
     */
    public double getTotalPayments(long debtId) throws DatabaseException {
        return getTotalAmountByType(debtId, TransactionType.PAYMENT);
    }
    
    /**
     * Calculates total loans disbursed for a debt
     */
    public double getTotalLoans(long debtId) throws DatabaseException {
        return getTotalAmountByType(debtId, TransactionType.LOAN);
    }
    
    /**
     * Calculates total interest charged on a debt
     */
    public double getTotalInterest(long debtId) throws DatabaseException {
        return getTotalAmountByType(debtId, TransactionType.INTEREST);
    }
    
    // ========== Helper Methods ==========
    
    /**
     * Creates a transaction object with generated ID
     */
    private Transaction createTransaction(long debtId, TransactionType type, double amount, 
                                        String description, String referenceNumber, 
                                        double balanceAfter) {
        long transactionId = IdGenerator.generateTransactionId();
        
        Transaction transaction = new Transaction(
            transactionId,
            debtId,
            type,
            amount,
            LocalDateTime.now()
        );
        
        transaction.setDescription(description);
        transaction.setReferenceNumber(referenceNumber);
        transaction.setBalanceAfter(balanceAfter);
        
        return transaction;
    }
    
    /**
     * Validates transaction amount
     */
    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidInputException("amount", "Amount must be greater than zero");
        }
        
        if (amount > 1_000_000_000) { // 1 billion limit
            throw new InvalidInputException("amount", "Amount exceeds maximum allowed value");
        }
    }
}
