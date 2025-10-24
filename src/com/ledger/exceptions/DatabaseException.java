package com.ledger.exceptions;

import java.sql.SQLException;

/**
 * Exception thrown when a database operation fails.
 * This includes connection errors, SQL execution errors, and data integrity violations.
 */
public class DatabaseException extends LedgerException {
    
    private final String sqlState;
    private final int errorCode;
    
    /**
     * Constructs a DatabaseException with a message.
     *
     * @param message the detail message
     */
    public DatabaseException(String message) {
        super(message, "DB_ERROR");
        this.sqlState = null;
        this.errorCode = 0;
    }
    
    /**
     * Constructs a DatabaseException with a message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying SQLException
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause, "DB_ERROR");
        
        if (cause instanceof SQLException) {
            SQLException sqlEx = (SQLException) cause;
            this.sqlState = sqlEx.getSQLState();
            this.errorCode = sqlEx.getErrorCode();
        } else {
            this.sqlState = null;
            this.errorCode = 0;
        }
    }
    
    /**
     * Constructs a DatabaseException wrapping a SQLException.
     *
     * @param message the detail message
     * @param sqlEx   the SQLException that caused this exception
     */
    public DatabaseException(String message, SQLException sqlEx) {
        super(message, sqlEx, "DB_ERROR");
        this.sqlState = sqlEx.getSQLState();
        this.errorCode = sqlEx.getErrorCode();
    }
    
    /**
     * Gets the SQL state code from the underlying SQLException.
     *
     * @return the SQL state, or null if not available
     */
    public String getSqlState() {
        return sqlState;
    }
    
    /**
     * Gets the vendor-specific error code from the underlying SQLException.
     *
     * @return the error code, or 0 if not available
     */
    public int getDatabaseErrorCode() {
        return errorCode;
    }
    
    /**
     * Checks if this exception represents a connection failure.
     *
     * @return true if this is a connection error
     */
    public boolean isConnectionError() {
        return sqlState != null && sqlState.startsWith("08");
    }
    
    /**
     * Checks if this exception represents a constraint violation.
     *
     * @return true if this is a constraint violation
     */
    public boolean isConstraintViolation() {
        return sqlState != null && sqlState.startsWith("23");
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        if (sqlState != null) {
            sb.append(" [SQLState: ").append(sqlState).append("]");
        }
        if (errorCode != 0) {
            sb.append(" [ErrorCode: ").append(errorCode).append("]");
        }
        return sb.toString();
    }
}
