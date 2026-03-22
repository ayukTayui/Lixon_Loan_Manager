package com.ledger.exceptions;

/**
 * Exception thrown when an operation cannot be performed due to business rule violations
 * or invalid state.
 * 
 * Examples:
 * - Attempting to delete a client with active debts
 * - Recording a payment larger than the debt balance
 * - Settling a debt that's already settled
 */
public class InvalidOperationException extends LedgerException {
    
    private final String operation;
    private final String reason;
    
    /**
     * Constructs an InvalidOperationException with a detail message.
     *
     * @param message the detail message
     */
    public InvalidOperationException(String message) {
        super(message, "INVALID_OPERATION");
        this.operation = null;
        this.reason = null;
    }
    
    /**
     * Constructs an InvalidOperationException with operation and reason.
     *
     * @param message   the detail message
     * @param operation the operation that failed
     * @param reason    the reason it failed
     */
    public InvalidOperationException(String message, String operation, String reason) {
        super(message, "INVALID_OPERATION");
        this.operation = operation;
        this.reason = reason;
    }
    
    /**
     * Constructs an InvalidOperationException with operation and reason (no custom message).
     *
     * @param operation the operation that failed
     * @param reason    the reason it failed
     */
    public InvalidOperationException(String operation, String reason) {
        super(String.format("Cannot perform '%s': %s", operation, reason), "INVALID_OPERATION");
        this.operation = operation;
        this.reason = reason;
    }
    
    /**
     * Gets the operation that failed.
     *
     * @return the operation name, or null if not specified
     */
    public String getOperation() {
        return operation;
    }
    
    /**
     * Gets the reason the operation failed.
     *
     * @return the reason, or null if not specified
     */
    public String getReason() {
        return reason;
    }
    
    @Override
    public String toString() {
        if (operation != null && reason != null) {
            return String.format("[INVALID_OPERATION] Operation: %s, Reason: %s - %s",
                               operation, reason, getMessage());
        }
        return super.toString();
    }
}
