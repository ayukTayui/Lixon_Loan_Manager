package com.ledger.dao;

import com.ledger.models.Transaction;
import com.ledger.enums.TransactionType;
import com.ledger.exceptions.DatabaseException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Transaction entity
 * Handles all database operations related to transactions
 */
public class TransactionDAO extends BaseDAO {
    
    /**
     * Creates a new transaction in the database
     */
    public void create(Transaction transaction) throws DatabaseException {
        String sql = "INSERT INTO transactions (transaction_id, debt_id, transaction_type, " +
                     "amount, transaction_date, description, reference_number, balance_after) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setLong(1, transaction.getTransactionId());
            pstmt.setLong(2, transaction.getDebtId());
            pstmt.setString(3, transaction.getType().name());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setTimestamp(5, Timestamp.valueOf(transaction.getTransactionDate()));
            pstmt.setString(6, transaction.getDescription());
            pstmt.setString(7, transaction.getReferenceNumber());
            pstmt.setDouble(8, transaction.getBalanceAfter());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Transaction created successfully: ID=" + transaction.getTransactionId());
            }
            
        } catch (SQLException e) {
            throw handleSQLException("Create transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Finds a transaction by ID
     */
    public Optional<Transaction> findById(long transactionId) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, transactionId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                logger.fine("Transaction found: ID=" + transactionId);
                return Optional.of(transaction);
            }
            
            logger.fine("Transaction not found: ID=" + transactionId);
            return Optional.empty();
            
        } catch (SQLException e) {
            throw handleSQLException("Find transaction by ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Updates a transaction
     */
    public void update(Transaction transaction) throws DatabaseException {
        String sql = "UPDATE transactions SET description = ?, reference_number = ? " +
                     "WHERE transaction_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, transaction.getDescription());
            pstmt.setString(2, transaction.getReferenceNumber());
            pstmt.setLong(3, transaction.getTransactionId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Transaction updated successfully: ID=" + transaction.getTransactionId());
            } else {
                logger.warning("Transaction not found for update: ID=" + transaction.getTransactionId());
            }
            
        } catch (SQLException e) {
            throw handleSQLException("Update transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Deletes a transaction by ID
     */
    public boolean delete(long transactionId) throws DatabaseException {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Transaction deleted successfully: ID=" + transactionId);
                return true;
            }
            
            logger.warning("Transaction not found for deletion: ID=" + transactionId);
            return false;
            
        } catch (SQLException e) {
            throw handleSQLException("Delete transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Retrieves all transactions
     */
    public List<Transaction> findAll() throws DatabaseException {
        String sql = "SELECT * FROM transactions ORDER BY transaction_date DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
            logger.info("Retrieved " + transactions.size() + " transactions");
            return transactions;
            
        } catch (SQLException e) {
            throw handleSQLException("Find all transactions", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Finds all transactions for a specific debt
     */
    public List<Transaction> findByDebtId(long debtId) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE debt_id = ? ORDER BY transaction_date";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
            logger.info("Found " + transactions.size() + " transactions for debt: " + debtId);
            return transactions;
            
        } catch (SQLException e) {
            throw handleSQLException("Find transactions by debt ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Finds transactions by type
     */
    public List<Transaction> findByType(TransactionType type) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_type = ? " +
                     "ORDER BY transaction_date DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, type.name());
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
            logger.info("Found " + transactions.size() + " transactions of type: " + type);
            return transactions;
            
        } catch (SQLException e) {
            throw handleSQLException("Find transactions by type", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Finds transactions within a date range
     */
    public List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) 
            throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_date BETWEEN ? AND ? " +
                     "ORDER BY transaction_date";
        List<Transaction> transactions = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
            logger.info("Found " + transactions.size() + " transactions between " + 
                       startDate + " and " + endDate);
            return transactions;
            
        } catch (SQLException e) {
            throw handleSQLException("Find transactions by date range", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Gets the total amount for a specific transaction type and debt
     */
    public double getTotalAmountByType(long debtId, TransactionType type) throws DatabaseException {
        String sql = "SELECT SUM(amount) FROM transactions WHERE debt_id = ? AND transaction_type = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);
            pstmt.setString(2, type.name());
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
            
        } catch (SQLException e) {
            throw handleSQLException("Get total amount by type", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Gets the count of transactions for a debt
     */
    public int getTransactionCount(long debtId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE debt_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
            
        } catch (SQLException e) {
            throw handleSQLException("Get transaction count", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Maps a ResultSet row to a Transaction object
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction(
            rs.getLong("transaction_id"),
            rs.getLong("debt_id"),
            TransactionType.valueOf(rs.getString("transaction_type")),
            rs.getDouble("amount"),
            rs.getTimestamp("transaction_date").toLocalDateTime()
        );
        
        // Set optional fields
        transaction.setDescription(rs.getString("description"));
        transaction.setReferenceNumber(rs.getString("reference_number"));
        transaction.setBalanceAfter(rs.getDouble("balance_after"));
        
        return transaction;
    }
}
