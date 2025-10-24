package com.ledger.exceptions;

/**
 * Base exception class for all custom exceptions in the Ledger application.
 * All custom exceptions should extend this class for consistent error handling.
 */
public class LedgerException extends RuntimeException {
    
    private String errorCode;
    
    /**
     * Constructs a new LedgerException with the specified detail message.
     *
     * @param message the detail message
     */
    public LedgerException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new LedgerException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public LedgerException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Constructs a new LedgerException with the specified detail message and error code.
     *
     * @param message   the detail message
     * @param errorCode a unique error code for this exception
     */
    public LedgerException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    /**
     * Constructs a new LedgerException with message, cause, and error code.
     *
     * @param message   the detail message
     * @param cause     the cause of the exception
     * @param errorCode a unique error code for this exception
     */
    public LedgerException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    /**
     * Gets the error code associated with this exception.
     *
     * @return the error code, or null if not set
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Returns a detailed error message including error code if available.
     *
     * @return formatted error message
     */
    @Override
    public String toString() {
        if (errorCode != null) {
            return String.format("[%s] %s", errorCode, getMessage());
        }
        return super.toString();
    }
}
