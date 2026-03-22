package com.ledger.exceptions;

/**
 * Exception thrown when a requested transaction is not found in the database.
 */
public class TransactionNotFoundException extends LedgerException {
    
    private final Long transactionId;
    
    /**
     * Constructs a TransactionNotFoundException with a detail message.
     *
     * @param message the detail message
     */
    public TransactionNotFoundException(String message) {
        super(message, "TRANSACTION_NOT_FOUND");
        this.transactionId = null;
    }
    
    /**
     * Constructs a TransactionNotFoundException for a specific transaction ID.
     *
     * @param message       the detail message
     * @param transactionId the ID of the transaction that was not found
     */
    public TransactionNotFoundException(String message, long transactionId) {
        super(message, "TRANSACTION_NOT_FOUND");
        this.transactionId = transactionId;
    }
    
    /**
     * Constructs a TransactionNotFoundException using just the transaction ID.
     *
     * @param transactionId the ID of the transaction that was not found
     */
    public TransactionNotFoundException(long transactionId) {
        super("Transaction not found with ID: " + transactionId, "TRANSACTION_NOT_FOUND");
        this.transactionId = transactionId;
    }
    
    /**
     * Gets the ID of the transaction that was not found.
     *
     * @return the transaction ID, or null if not specified
     */
    public Long getTransactionId() {
        return transactionId;
    }
    
    @Override
    public String toString() {
        if (transactionId != null) {
            return String.format("[TRANSACTION_NOT_FOUND] Transaction ID: %d - %s", 
                               transactionId, getMessage());
        }
        return super.toString();
    }
}
