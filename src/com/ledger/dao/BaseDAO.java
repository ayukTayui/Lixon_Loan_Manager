package com.ledger.dao;

import com.ledger.database.DatabaseConnection;
import com.ledger.exceptions.DatabaseException;

import java.sql.*;
import java.util.logging.Logger;

/**
 * Base DAO class providing common database operations and resource management.
 * All specific DAO classes should extend this class.
 */
public abstract class BaseDAO {
    protected static final Logger logger = Logger.getLogger(BaseDAO.class.getName());
    
    /**
     * Gets a database connection from the connection pool
     */
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    
    /**
     * Safely closes database resources
     */
    protected void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            logger.warning("Error closing database resources: " + e.getMessage());
        }
    }
    
    /**
     * Safely closes connection and statement
     */
    protected void closeResources(Connection conn, Statement stmt) {
        closeResources(conn, stmt, null);
    }
    
    /**
     * Wraps SQLException in custom DatabaseException
     */
    protected DatabaseException handleException(String operation, SQLException e) {
        String message = String.format("Database error during %s: %s", operation, e.getMessage());
        logger.severe(message);
        return new DatabaseException(message, e);
    }
}
