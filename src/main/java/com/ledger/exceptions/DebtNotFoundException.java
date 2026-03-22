package com.ledger.exceptions;

/**
 * Exception thrown when a requested debt/loan is not found in the database.
 */
public class DebtNotFoundException extends LedgerException {
    
    private final Long debtId;
    
    /**
     * Constructs a DebtNotFoundException with a detail message.
     *
     * @param message the detail message
     */
    public DebtNotFoundException(String message) {
        super(message, "DEBT_NOT_FOUND");
        this.debtId = null;
    }
    
    /**
     * Constructs a DebtNotFoundException for a specific debt ID.
     *
     * @param message the detail message
     * @param debtId  the ID of the debt that was not found
     */
    public DebtNotFoundException(String message, long debtId) {
        super(message, "DEBT_NOT_FOUND");
        this.debtId = debtId;
    }
    
    /**
     * Constructs a DebtNotFoundException using just the debt ID.
     *
     * @param debtId the ID of the debt that was not found
     */
    public DebtNotFoundException(long debtId) {
        super("Debt not found with ID: " + debtId, "DEBT_NOT_FOUND");
        this.debtId = debtId;
    }
    
    /**
     * Gets the ID of the debt that was not found.
     *
     * @return the debt ID, or null if not specified
     */
    public Long getDebtId() {
        return debtId;
    }
    
    @Override
    public String toString() {
        if (debtId != null) {
            return String.format("[DEBT_NOT_FOUND] Debt ID: %d - %s", debtId, getMessage());
        }
        return super.toString();
    }
}
