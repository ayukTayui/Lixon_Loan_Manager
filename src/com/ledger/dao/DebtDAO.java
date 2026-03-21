package com.ledger.dao;

import com.ledger.enums.DebtStatus;
import com.ledger.exceptions.DatabaseException;
import com.ledger.exceptions.DebtNotFoundException;
import com.ledger.models.Debt;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import java.util.logging.Logger;

public class DebtDAO extends BaseDAO {
    private static final Logger logger = Logger.getLogger(DebtDAO.class.getName());
    
    /**
     * Creates a new debt in the database
     */
    public void create(Debt debt) throws DatabaseException {
        String sql = "INSERT INTO debts (debt_id, client_id, description, principal_amount, " +
                     "current_balance, interest_rate, start_date, due_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setLong(1, debt.getDebtId());
            pstmt.setLong(2, debt.getClientId());
            pstmt.setString(3, debt.getDescription());
            // Ledger-first: principal_amount is no longer authoritative; keep DB satisfied with 0.00
            pstmt.setDouble(4, 0.0);
            pstmt.setDouble(5, debt.getCurrentBalance());
            pstmt.setDouble(6, debt.getInterestRate());
            pstmt.setDate(7, Date.valueOf(debt.getStartDate()));
            
            if (debt.getDueDate() != null) {
                pstmt.setDate(8, Date.valueOf(debt.getDueDate()));
            } else {
                pstmt.setNull(8, Types.DATE);
            }
            
            pstmt.setString(9, debt.getStatus().name());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Debt created successfully: " + debt.getDebtId());
            }
            
        } catch (SQLException e) {
            throw handleException("create debt", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Updates an existing debt
     */
    public void update(Debt debt) throws DatabaseException {
        String sql = "UPDATE debts SET description = ?, current_balance = ?, " +
                     "interest_rate = ?, due_date = ?, status = ?, " +
                     "updated_at = CURRENT_TIMESTAMP WHERE debt_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, debt.getDescription());
            pstmt.setDouble(2, debt.getCurrentBalance());
            pstmt.setDouble(3, debt.getInterestRate());
            
            if (debt.getDueDate() != null) {
                pstmt.setDate(4, Date.valueOf(debt.getDueDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }
            
            pstmt.setString(5, debt.getStatus().name());
            pstmt.setLong(6, debt.getDebtId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DebtNotFoundException("Debt not found with ID: " + debt.getDebtId());
            }
            
            logger.info("Debt updated successfully: " + debt.getDebtId());
            
        } catch (SQLException e) {
            throw handleException("update debt", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Updates the balance of a debt using an existing connection (for service-level transactions).
     * Does NOT close the provided connection.
     */
    public void updateBalance(Connection conn, long debtId, double newBalance) throws DatabaseException {
        String sql = "UPDATE debts SET current_balance = ?, " +
                "status = CASE WHEN ? = 0 THEN 'SETTLED' " +
                "              WHEN status = 'SETTLED' AND ? > 0 THEN 'ACTIVE' " +
                "              ELSE status END, " +
                "updated_at = CURRENT_TIMESTAMP " +
                "WHERE debt_id = ?";

        PreparedStatement pstmt = null;

        try {
            pstmt = conn.prepareStatement(sql);

            pstmt.setDouble(1, newBalance);
            pstmt.setDouble(2, newBalance);
            pstmt.setDouble(3, newBalance);
            pstmt.setLong(4, debtId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new DebtNotFoundException("Debt not found with ID: " + debtId);
            }

            logger.fine("Debt balance updated: " + debtId + " -> " + newBalance);

        } catch (SQLException e) {
            throw handleException("update debt balance (tx conn)", e);
        } finally {
            closeResources(null, pstmt);
        }
    }

    /**
     * Updates the balance of a debt
     */
    public void updateBalance(long debtId, double newBalance) throws DatabaseException {
        String sql = "UPDATE debts SET current_balance = ?, " +
                "status = CASE WHEN ? = 0 THEN 'SETTLED' " +
                "              WHEN status = 'SETTLED' AND ? > 0 THEN 'ACTIVE' " +
                "              ELSE status END, " +
                "updated_at = CURRENT_TIMESTAMP " +
                "WHERE debt_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);

            pstmt.setDouble(1, newBalance);
            pstmt.setDouble(2, newBalance);
            pstmt.setDouble(3, newBalance);
            pstmt.setLong(4, debtId);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new DebtNotFoundException("Debt not found with ID: " + debtId);
            }

            logger.fine("Debt balance updated: " + debtId + " -> " + newBalance);

        } catch (SQLException e) {
            throw handleException("update debt balance", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }

    /**
     * Finds a debt by ID
     */
    public Debt findById(long debtId) throws DatabaseException {
        String sql = "SELECT * FROM debts WHERE debt_id = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);

            rs = pstmt.executeQuery();

            if (rs.next()) {
                Debt debt = mapResultSetToDebt(rs);
                logger.fine("Debt found: " + debtId);
                return debt;
            } else {
                throw new DebtNotFoundException("Debt not found with ID: " + debtId);
            }

        } catch (SQLException e) {
            throw handleException("find debt by ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Deletes a debt by ID (cascades to transactions)
     */
    public void delete(long debtId) throws DatabaseException {
        String sql = "DELETE FROM debts WHERE debt_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new DebtNotFoundException("Debt not found with ID: " + debtId);
            }
            
            logger.info("Debt deleted successfully: " + debtId);
            
        } catch (SQLException e) {
            throw handleException("delete debt", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Retrieves all debts
     */
    public List<Debt> findAll() throws DatabaseException {
        String sql = "SELECT * FROM debts ORDER BY start_date DESC";
       List<Debt> debts = new ArrayList<>();
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                debts.add(mapResultSetToDebt(rs));
            }
            
            logger.fine("Retrieved " + debts.size() + " debts");
            return debts;
            
        } catch (SQLException e) {
            throw handleException("find all debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Finds all debts for a specific client
     */
    public List<Debt> findByClientId(long clientId) throws DatabaseException {
        String sql = "SELECT * FROM debts WHERE client_id = ? ORDER BY start_date DESC";
        List<Debt> debts = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, clientId);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                debts.add(mapResultSetToDebt(rs));
            }
            
            logger.fine("Found " + debts.size() + " debts for client: " + clientId);
            return debts;
            
        } catch (SQLException e) {
            throw handleException("find debts by client ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Finds debts by status
     */
    public List<Debt> findByStatus(DebtStatus status) throws DatabaseException {
        String sql = "SELECT * FROM debts WHERE status = ? ORDER BY start_date DESC";
        List<Debt> debts = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status.name());
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                debts.add(mapResultSetToDebt(rs));
            }
            
            logger.fine("Found " + debts.size() + " debts with status: " + status);
            return debts;
            
        } catch (SQLException e) {
            throw handleException("find debts by status", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Finds active debts (status = ACTIVE and balance > 0)
     */
    public List<Debt> findActiveDebts() throws DatabaseException {
        String sql = "SELECT * FROM debts WHERE status = 'ACTIVE' AND current_balance > 0 " +
                     "ORDER BY start_date DESC";
        List<Debt> debts = new ArrayList<>();
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                debts.add(mapResultSetToDebt(rs));
            }
            
            return debts;
            
        } catch (SQLException e) {
            throw handleException("find active debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Finds overdue debts
     */
    public List<Debt> findOverdueDebts() throws DatabaseException {
        String sql = "SELECT * FROM debts WHERE due_date < CURDATE() " +
                     "AND status = 'ACTIVE' AND current_balance > 0 " +
                     "ORDER BY due_date";
        List<Debt> debts = new ArrayList<>();
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                debts.add(mapResultSetToDebt(rs));
            }
            
            return debts;
            
        } catch (SQLException e) {
            throw handleException("find overdue debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    

    
    /**
     * Gets total outstanding debt across all debts
     */
    public double getTotalOutstanding() throws DatabaseException {
        String sql = "SELECT SUM(current_balance) as total FROM debts WHERE status = 'ACTIVE'";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            return 0.0;
            
        } catch (SQLException e) {
            throw handleException("get total outstanding", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Counts debts for a client
     */
    public int countByClient(long clientId) throws DatabaseException {
        String sql = "SELECT COUNT(*) as total FROM debts WHERE client_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, clientId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
            
        } catch (SQLException e) {
            throw handleException("count debts by client", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Counts all debts
     */
    public int countAll() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM debts";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw handleException("count all debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Counts debts by status
     */
    public int countByStatus(DebtStatus status) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM debts WHERE status = ?";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status.name());

            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw handleException("count debts by status", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    /**
     * Counts active debts (status='ACTIVE' and current_balance > 0)
     */
    public int countActiveDebts() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM debts WHERE status = 'ACTIVE' AND current_balance > 0";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw handleException("count active debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }

    /**
     * Counts overdue debts (same condition as findOverdueDebts)
     */
    public int countOverdueDebts() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM debts WHERE due_date < CURDATE() " +
                "AND status = 'ACTIVE' AND current_balance > 0";

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;

        } catch (SQLException e) {
            throw handleException("count overdue debts", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Checks if a debt exists
     */
    public boolean exists(long debtId) throws DatabaseException {
        String sql = "SELECT 1 FROM debts WHERE debt_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, debtId);
            
            rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            throw handleException("check debt exists", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Maps ResultSet row to Debt object
     */
    private Debt mapResultSetToDebt(ResultSet rs) throws SQLException {
        long debtId = rs.getLong("debt_id");
        long clientId = rs.getLong("client_id");
        String description = rs.getString("description");
        double interestRate = rs.getDouble("interest_rate");

        Date start = rs.getDate("start_date");
        LocalDate startDate = (start == null) ? null : start.toLocalDate();

        Debt debt = new Debt(
                debtId,
                clientId,
                description,
                interestRate,
                startDate
        );

        // Ledger-first: cached balance comes from DB; principal_amount is ignored
        debt.setCurrentBalance(rs.getDouble("current_balance"));

        Date due = rs.getDate("due_date");
        debt.setDueDate(due == null ? null : due.toLocalDate());

        String status = rs.getString("status");
        if (status != null && !status.trim().isEmpty()) {
            debt.setStatus(com.ledger.enums.DebtStatus.valueOf(status.trim()));
        }

        return debt;
    }
}
