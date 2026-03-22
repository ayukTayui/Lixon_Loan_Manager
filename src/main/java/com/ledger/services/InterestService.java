package com.ledger.services;

import com.ledger.dao.DebtDAO;
import com.ledger.enums.DebtStatus;
import com.ledger.exceptions.DatabaseException;
import com.ledger.exceptions.InvalidInputException;
import com.ledger.exceptions.InvalidOperationException;
import com.ledger.models.Debt;

import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for managing interest calculations and application.
 * Contains business logic for interest operations.
 */
public class InterestService {
    private static final Logger logger = Logger.getLogger(InterestService.class.getName());
    
    private final DebtService debtService;
    private final TransactionService transactionService;
    private final DebtDAO debtDAO;
    
    /**
     * Constructor initializing service dependencies
     */
    public InterestService() {
        this.debtService = new DebtService();
        this.transactionService = new TransactionService();
        this.debtDAO = new DebtDAO();
    }
    
    /**
     * Constructor with dependency injection
     */
    public InterestService(DebtService debtService, TransactionService transactionService, DebtDAO debtDAO) {
    if (debtService == null || transactionService == null || debtDAO == null) {
        throw new IllegalArgumentException("Dependencies cannot be null");
    }
    this.debtService = debtService;
    this.transactionService = transactionService;
    this.debtDAO = debtDAO;
}
    
    /**
     * Calculates interest for a debt
     */
    public double calculateInterest(long debtId, int months) throws DatabaseException {
        Debt debt = debtService.getDebt(debtId);
        
        if (months <= 0) {
            throw new InvalidInputException("months", "Number of months must be greater than zero");
        }
        
        double interest = debt.getCurrentBalance() * debt.getInterestRate() * months;
        
        logger.fine(String.format("Calculated interest for debt %d: %.2f (Balance=%.2f, Rate=%.4f, Months=%d)",
                                debtId, interest, debt.getCurrentBalance(), debt.getInterestRate(), months));
        
        return interest;
    }
    
    /**
     * Applies interest to a specific debt
     */
    public void applyInterest(long debtId, int months) throws DatabaseException {
        Debt debt = debtService.getDebt(debtId);
        
        // Check if debt is active
        if (debt.getStatus() != DebtStatus.ACTIVE && debt.getStatus() != DebtStatus.OVERDUE) {
            throw new InvalidOperationException(
                "apply interest",
                "Interest can only be applied to active or overdue debts"
            );
        }
        
        // Check if debt has outstanding balance
        if (debt.getCurrentBalance() <= 0) {
            logger.info("Debt " + debtId + " has no outstanding balance. Skipping interest.");
            return;
        }
        
        // Calculate interest
        double interestAmount = calculateInterest(debtId, months);
        
        if (interestAmount <= 0) {
            logger.info("Interest amount is zero. Skipping transaction.");
            return;
        }
        
        // Record interest transaction
        String description = String.format("Interest applied for %d month(s) at %.2f%% rate",
                                         months, debt.getInterestRate() * 100);
        
        transactionService.recordInterest(debtId, interestAmount, description);
        
        logger.info(String.format("Interest applied: Debt=%d, Amount=%.2f, Months=%d",
                                debtId, interestAmount, months));
    }
    
    /**
     * Applies interest to multiple debts
     */
    public int applyInterestToDebts(List<Long> debtIds, int months) throws DatabaseException {
        if (debtIds == null || debtIds.isEmpty()) {
            throw new InvalidInputException("Debt list cannot be empty");
        }
        
        int successCount = 0;
        int skippedCount = 0;
        int failedCount = 0;
        
        for (long debtId : debtIds) {
            try {
                applyInterest(debtId, months);
                successCount++;
            } catch (InvalidOperationException e) {
                // Debt not eligible for interest (settled, etc.)
                skippedCount++;
                logger.fine("Skipped debt " + debtId + ": " + e.getMessage());
            } catch (Exception e) {
                // Other errors
                failedCount++;
                logger.warning("Failed to apply interest to debt " + debtId + ": " + e.getMessage());
            }
        }
        
        logger.info(String.format("Interest application complete: Success=%d, Skipped=%d, Failed=%d",
                                successCount, skippedCount, failedCount));
        
        return successCount;
    }
    
    /**
     * Applies interest to all active debts
     */
    public int applyInterestToAllActiveDebts(int months) throws DatabaseException {
        List<Debt> activeDebts = debtDAO.findByStatus(DebtStatus.ACTIVE);
        
        int successCount = 0;
        
        for (Debt debt : activeDebts) {
            if (debt.getCurrentBalance() > 0) {
                try {
                    applyInterest(debt.getDebtId(), months);
                    successCount++;
                } catch (Exception e) {
                      logger.warning("Failed to apply interest to debt " + debt.getDebtId() +
                                 ": " + e.getMessage());
                }
            }
        }
        
        logger.info("Applied interest to " + successCount + " active debts");
        return successCount;
    }
    
    /**
     * Applies interest to all overdue debts
     */
    public int applyInterestToAllOverdueDebts(int months) throws DatabaseException {
        List<Debt> overdueDebts = debtDAO.findOverdueDebts();
        
        int successCount = 0;
        
        for (Debt debt : overdueDebts) {
            try {
                applyInterest(debt.getDebtId(), months);
                successCount++;
            } catch (Exception e) {
                logger.warning("Failed to apply interest to overdue debt " + debt.getDebtId() + 
                             ": " + e.getMessage());
            }
        }
        
        logger.info("Applied interest to " + successCount + " overdue debts");
        return successCount;
    }
    
    /**
     * Calculates total interest that would be applied to a debt
     */
    public double calculateTotalInterest(long debtId, int months) throws DatabaseException {
        return calculateInterest(debtId, months);
    }
    
    /**
     * Calculates interest for multiple months as a breakdown
     */
    public double[] calculateInterestBreakdown(long debtId, int months) throws DatabaseException {
        Debt debt = debtService.getDebt(debtId);
        double[] breakdown = new double[months];
        double balance = debt.getCurrentBalance();
        
        for (int i = 0; i < months; i++) {
            double monthlyInterest = balance * debt.getInterestRate();
            breakdown[i] = monthlyInterest;
            balance += monthlyInterest;
        }
        
        return breakdown;
    }
    
    /**
     * Gets the effective annual rate for a debt
     */
    public double getEffectiveAnnualRate(long debtId) throws DatabaseException {
        Debt debt = debtService.getDebt(debtId);
        
        // Assuming the interest rate is monthly, convert to annual
        double monthlyRate = debt.getInterestRate();
        double annualRate = Math.pow(1 + monthlyRate, 12) - 1;
        
        return annualRate;
    }
}
