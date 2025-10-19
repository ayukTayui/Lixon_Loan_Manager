package com.ledger.services;

import com.ledger.entities.Debtor;
import com.ledger.entities.Ledger;
import com.ledger.entities.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class LedgerService {
    private static final Logger logger = Logger.getLogger(LedgerService.class.getName());
    private final Ledger ledger;

    public LedgerService(Ledger ledger) {
        this.ledger = ledger;
        logger.info("LedgerService initialized");
    }

    /* Adds a transaction and updates debtor's transaction list and balance
     */
    public void addTransaction(long debtorId, String name, String contact,
                               float amount, String transactionType, float interestRate) {
        logger.info("Adding transaction for debtor ID: " + debtorId);

        // Get or create a debtor
        Debtor debtor = getOrCreateDebtor(debtorId, name, contact, amount,interestRate);

        // Create transaction
        long transactionId = generateTransactionId();
        Transaction transaction = new Transaction(
                transactionId,
                debtorId,
                LocalDate.now(),
                amount,
                transactionType
        );

        // Add to ledger
        ledger.addTransaction(transaction);

        // Add to debtor's transaction list
        debtor.addTransaction(transaction);

        // Update debtor's balance
        updateDebtorBalance(debtor, amount, transactionType);

        logger.info("Transaction added: ID=" + transactionId +
                ", Amount=" + amount + ", Type=" + transactionType);
    }

/**
 * Updates debtor's basic information (name, contact, interest rate)
 * Note: Use transactions to modify debt amounts, not this method
 */
public void updateDebtor(long debtorId, String name, String contact, float interestRate) {
    logger.info("Updating debtor with ID: " + debtorId);
    
    Debtor debtor = findDebtorById(debtorId);
    
    // Update only the fields that are provided (non-null/non-empty)
    if (name != null && !name.trim().isEmpty()) {
        debtor.setName(name);
        logger.fine("Updated name for debtor " + debtorId);
    }
    
    if (contact != null && !contact.trim().isEmpty()) {
        debtor.setContact(contact);
        logger.fine("Updated contact for debtor " + debtorId);
    }
    
    if (interestRate >= 0) {
        debtor.setInterestRate(interestRate);
        logger.fine("Updated interest rate for debtor " + debtorId);
    }
    
    logger.info("Debtor " + debtorId + " updated successfully");
}


    /**
     * Delete transaction By Transaction ID
     */
public void deleteTransaction(long transactionId) {
        Optional<Transaction> transactionOpt = getTransactionById(transactionId);
        if (transactionOpt.isEmpty()) {
            logger.warning("Transaction not found: ID=" + transactionId);
            System.out.println("Error: Transaction with ID " + transactionId + " not found.");
            return;
        }
        
        Transaction transaction = transactionOpt.get();
        ledger.removeTransaction(transactionId);
        
        // Update debtor's balance and remove from their list
        Debtor debtor = findDebtorById(transaction.getDebtorId());
        updateDebtorBalance(debtor, transaction.getAmount(), transaction.getTransactionType());
        debtor.removeTransaction(transaction);
        debtor.setDebtAmount(0);
        logger.info("Transaction deleted successfully: ID=" + transactionId);
        System.out.println(debtor.toString());
    }

    /**
     * Gets transactions for a specific debtor
     */
    public List<Transaction> getDebtorTransactions(long debtorId) {
        Debtor debtor = findDebtorById(debtorId);
        return new ArrayList<>(debtor.getTransactions());
    }

    /**
     * Adds a new debtor or retrieves an existing one
     */
    public Debtor getOrCreateDebtor(long debtorId, String name, String contact,float debtAmount,float interestRate) {
        return ledger.getDebtorById(debtorId)
                .orElseGet(() -> {
                    logger.info("Creating new debtor with ID: " + debtorId);
                    Debtor newDebtor = new Debtor(name, contact, debtAmount, debtorId, interestRate,new ArrayList<>());
                    ledger.addDebtor(newDebtor);
                    return newDebtor;
                });
    }

    /**
     * Gets all debtors
     */
    public List<Debtor> getAllDebtors() {
        return ledger.getDebtors();
    }

    public Optional<Transaction> getTransactionById(long transactionId) {
        Optional<Transaction> foundTransaction = ledger.getTransactions().stream()
                .filter(transaction -> transaction.getTransactionId() == transactionId)
                .findFirst();
        if (foundTransaction.isPresent()) {
            logger.info("Transaction found: " + foundTransaction.get().toString());
        } else {
            logger.info("Transaction not found with ID: " + transactionId);
        }

        return foundTransaction;
    }

    /**
     * Gets all transactions
     */
    public List<Transaction> getAllTransactions() {
        return ledger.getTransactions();
    }


    /**
     * Calculates and applies interest to a debtor's outstanding debt
     * @param period - number of periods (e.g., months) to calculate interest for
     */
    public void applyInterest(long debtorId, int period) {
        Debtor debtor = findDebtorById(debtorId);
        float currentDebt = debtor.getDebtAmount();
        
        if (currentDebt <= 0) {
            logger.info("No outstanding debt for debtor " + debtorId);
            return;
        }

        // Calculate interest: principal * rate * time
        float interestAmount = currentDebt * debtor.getInterestRate() * (period);
        
        // Add interest as a transaction
        long transactionId = generateTransactionId();
        Transaction interestTransaction = new Transaction(
            transactionId,
            debtorId,
            LocalDate.now(),
            interestAmount,
            "interest"
        );
        
        ledger.addTransaction(interestTransaction);
        debtor.getTransactions().add(interestTransaction);
        debtor.setDebtAmount(currentDebt + interestAmount);
        
        logger.info("Applied interest of " + interestAmount + " to debtor " + debtorId);
    }

    /**
     * Applies interest to all debtors with outstanding debt
     */
    public void applyInterestToAll(int period) {
        for (Debtor debtor : getDebtorsWithOutstandingDebt()) {
            applyInterest(debtor.getDebtorId(), period);
        }
    }

    /**
     * Updates debtor balance based on a transaction type
     */
    private void updateDebtorBalance(Debtor debtor, float amount, String transactionType) {
        float currentAmount = debtor.getDebtAmount();
        
        switch (transactionType.toLowerCase()) {
            case "loan":
            case "interest":
                debtor.setDebtAmount(currentAmount + amount);
                logger.fine("Increased debt by " + amount);
                break;
            case "payment":
            case "refund":
                debtor.setDebtAmount(currentAmount - amount);
                logger.fine("Decreased debt by " + amount);
                break;
            default:
                // For unknown types, just add to debt
                debtor.setDebtAmount(currentAmount + amount);
                logger.warning("Unknown transaction type: " + transactionType);
        }
        ledger.addDebtor( debtor);
    }

    /**
     * Finds debtor by ID
     * @throws IllegalArgumentException if debtor not found
     */
    public Debtor findDebtorById(long debtorId) {
        logger.fine("Searching for debtor with ID: " + debtorId);
        
        return ledger.getDebtorById(debtorId)
                .orElseThrow(() -> {
                    logger.warning("Debtor not found with ID: " + debtorId);
                    return new IllegalArgumentException("Debtor not found with id: " + debtorId);
                });
    }

    /**
     * Checks if debtor exists
     */
    public boolean debtorExists(long debtorId) {
        return ledger.debtorExists(debtorId);
    }

    /**
     * Calculates total debt across all debtors
     */
    public float getTotalDebt() {
        return getAllDebtors().stream()
                .map(Debtor::getDebtAmount)
                .reduce(0f, Float::sum);
    }

    /**
     * Gets debtors with outstanding debt
     */
    public List<Debtor> getDebtorsWithOutstandingDebt() {
        List<Debtor> debtors = new ArrayList<>();
        for (Debtor debtor : getAllDebtors()) {
            if (debtor.getDebtAmount() > 0) {
                debtors.add(debtor);
            }
        }
        return debtors;
    }

    /**
     * Generates unique transaction ID
     */
    private long generateTransactionId() {
        return System.currentTimeMillis() + 
               (long)(Math.random() * 1000);
    }
}
