package com.ledger.dao;

import com.ledger.enums.TransactionType;
import com.ledger.exceptions.DatabaseException;
import com.ledger.exceptions.TransactionNotFoundException;
import com.ledger.models.Transaction;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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
            throw handleException("Create transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Creates a new transaction using an existing connection (for service-level transactions).
     * Does NOT close the provided connection.
     */
    public void create(Connection conn, Transaction transaction) throws DatabaseException {
        String sql = "INSERT INTO transactions (transaction_id, debt_id, transaction_type, " +
                "amount, transaction_date, description, reference_number, balance_after) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(sql);

            pstmt.setLong(1, transaction.getTransactionId());
            pstmt.setLong(2, transaction.getDebtId());
            pstmt.setString(3, transaction.getType().name());
            pstmt.setDouble(4, transaction.getAmount());
            Timestamp ts = Timestamp.valueOf(transaction.getTransactionDate());
            System.out.println("Sending timestamp to DB: " + ts.toString());  // Prints like "2026-03-13 14:30:45.123"
            pstmt.setTimestamp(5, ts);
            pstmt.setString(6, transaction.getDescription());
            pstmt.setString(7, transaction.getReferenceNumber());
            pstmt.setDouble(8, transaction.getBalanceAfter());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                logger.info("Transaction created successfully: ID=" + transaction.getTransactionId());
            }

        } catch (SQLException e) {
            throw handleException("Create transaction (tx conn)", e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    /**
     * Finds a NON-deleted transaction by ID
     */
    public Transaction findById(long transactionId) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_id = ? AND is_deleted = 0";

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
                return transaction;
            }

            throw new TransactionNotFoundException(transactionId);

        } catch (SQLException e) {
            throw handleException("find transaction by ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Updates a NON-deleted transaction
     */
    public void update(Transaction transaction) throws DatabaseException {
        String sql = "UPDATE transactions SET description = ?, reference_number = ? " +
                "WHERE transaction_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, transaction.getDescription());
            pstmt.setString(2, transaction.getReferenceNumber());
            pstmt.setLong(3, transaction.getTransactionId());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new TransactionNotFoundException(transaction.getTransactionId());
            }

            logger.info("Transaction updated successfully: ID=" + transaction.getTransactionId());

        } catch (SQLException e) {
            throw handleException("update transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Soft-deletes a transaction by ID (audit-safe).
     * Does NOT adjust any debt balances.
     */
    public void delete(long transactionId) throws DatabaseException {
        String sql = "UPDATE transactions " +
                "SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP " +
                "WHERE transaction_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, transactionId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new TransactionNotFoundException(transactionId);
            }

            logger.info("Transaction soft-deleted successfully: ID=" + transactionId);

        } catch (SQLException e) {
            throw handleException("soft delete transaction", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Soft-deletes a transaction by ID with a reason (audit-safe).
     */
    public void softDelete(long transactionId, String reason) throws DatabaseException {
        String sql = "UPDATE transactions " +
                "SET is_deleted = 1, deleted_at = CURRENT_TIMESTAMP, deleted_reason = ? " +
                "WHERE transaction_id = ? AND is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, reason);
            pstmt.setLong(2, transactionId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new TransactionNotFoundException(transactionId);
            }

            logger.info("Transaction soft-deleted successfully: ID=" + transactionId);

        } catch (SQLException e) {
            throw handleException("soft delete transaction (with reason)", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Retrieves all NON-deleted transactions
     */
    public List<Transaction> findAll() throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE is_deleted = 0 ORDER BY transaction_date DESC";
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
            throw handleException("find all transactions", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Finds all NON-deleted transactions for a specific debt
     */
    public List<Transaction> findByDebtId(long debtId) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE debt_id = ? AND is_deleted = 0 ORDER BY transaction_date";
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
            throw handleException("find transactions by debt ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Finds NON-deleted transactions by type
     */
    public List<Transaction> findByType(TransactionType type) throws DatabaseException {
        String sql = "SELECT * FROM transactions WHERE transaction_type = ? AND is_deleted = 0 " +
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
            throw handleException("find transactions by type", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Finds NON-deleted transactions within a date range
     */
    public List<Transaction> findByDateRange(LocalDateTime startDate, LocalDateTime endDate)
            throws DatabaseException {
        String sql = "SELECT * FROM transactions " +
                "WHERE transaction_date BETWEEN ? AND ? AND is_deleted = 0 " +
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
            throw handleException("find transactions by date range", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Gets the total amount for a specific transaction type and debt (NON-deleted only)
     */
    public double getTotalAmountByType(long debtId, TransactionType type) throws DatabaseException {
        String sql = "SELECT SUM(amount) FROM transactions " +
                "WHERE debt_id = ? AND transaction_type = ? AND is_deleted = 0";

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
            throw handleException("get total amount by type", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Gets the count of transactions for a debt (NON-deleted only)
     */
    public int getTransactionCount(long debtId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE debt_id = ? AND is_deleted = 0";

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
            throw handleException("get transaction count", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Counts all NON-deleted transactions
     */
    public int countAllNonDeleted() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE is_deleted = 0";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw handleException("count all transactions", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Gets totals across ALL debts grouped by transaction type (NON-deleted only).
     * Example result: {LOAN=1000.0, PAYMENT=250.0, INTEREST=30.0}
     */
    public Map<TransactionType, Double> getTotalsByTypeAllDebts() throws DatabaseException {
        String sql = "SELECT transaction_type, COALESCE(SUM(amount), 0) AS total " +
                "FROM transactions " +
                "WHERE is_deleted = 0 " +
                "GROUP BY transaction_type";

        Map<TransactionType, Double> totals = new EnumMap<>(TransactionType.class);

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                TransactionType type = TransactionType.valueOf(rs.getString("transaction_type"));
                double total = rs.getDouble("total");
                totals.put(type, total);
            }

            return totals;

        } catch (SQLException e) {
            throw handleException("get totals by type (all debts)", e);
        } finally {
            closeResources(conn, stmt, rs);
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

        transaction.setDescription(rs.getString("description"));
        transaction.setReferenceNumber(rs.getString("reference_number"));
        transaction.setBalanceAfter(rs.getDouble("balance_after"));

        return transaction;
    }
}
