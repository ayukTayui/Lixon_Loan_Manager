package com.ledger.dao;

import com.ledger.database.DatabaseConnection;
import com.ledger.exceptions.ClientNotFoundException;
import com.ledger.exceptions.DatabaseException;
import com.ledger.models.Client;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Data Access Object for Client entity.
 * Handles all database operations related to clients.
 */
public class ClientDAO extends BaseDAO {
    private static final Logger logger = Logger.getLogger(ClientDAO.class.getName());

    /**
     * Creates a new client in the database
     */
    public void create(Client client) throws DatabaseException {
        String sql = "INSERT INTO clients (client_id, name, contact, email, registration_date, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setLong(1, client.getClientId());
            pstmt.setString(2, client.getName());
            pstmt.setString(3, client.getContact());
            pstmt.setString(4, client.getEmail());
            pstmt.setDate(5, Date.valueOf(client.getRegistrationDate()));
            pstmt.setString(6, client.getNotes());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Client created successfully: " + client.getClientId());
            }
            
        } catch (SQLException e) {
            throw handleException("create client", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Finds a client by ID
     */
    public Client findById(long clientId) throws DatabaseException {
        String sql = "SELECT * FROM clients WHERE client_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, clientId);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Client client = mapResultSetToClient(rs);
                logger.fine("Client found: " + clientId);
                return client;
            } else {
                throw new ClientNotFoundException("Client not found with ID: " + clientId);
            }
            
        } catch (SQLException e) {
            throw handleException("find client by ID", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Updates an existing client
     */
    public void update(Client client) throws DatabaseException {
        String sql = "UPDATE clients SET name = ?, contact = ?, email = ?, notes = ?, " +
                     "updated_at = CURRENT_TIMESTAMP WHERE client_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, client.getName());
            pstmt.setString(2, client.getContact());
            pstmt.setString(3, client.getEmail());
            pstmt.setString(4, client.getNotes());
            pstmt.setLong(5, client.getClientId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new ClientNotFoundException("Client not found with ID: " + client.getClientId());
            }
            
            logger.info("Client updated successfully: " + client.getClientId());
            
        } catch (SQLException e) {
            throw handleException("update client", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Deletes a client by ID (cascades to debts and transactions)
     */
    public void delete(long clientId) throws DatabaseException {
        String sql = "DELETE FROM clients WHERE client_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, clientId);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new ClientNotFoundException("Client not found with ID: " + clientId);
            }
            
            logger.info("Client deleted successfully: " + clientId);
            
        } catch (SQLException e) {
            throw handleException("delete client", e);
        } finally {
            closeResources(conn, pstmt);
        }
    }
    
    /**
     * Retrieves all clients
     */
    public List<Client> findAll() throws DatabaseException {
        String sql = "SELECT * FROM clients ORDER BY name";
        List<Client> clients = new ArrayList<>();
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }

            if (clients.isEmpty()) {
                logger.warning("No clients found");
            }  else {
                logger.fine("Retrieved " + clients.size() + " clients");
            }
                return clients;

        } catch (SQLException e) {
            throw handleException("find all clients", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Finds clients by name (partial match)
     */
    public List<Client> findByName(String name) throws DatabaseException {
        String sql = "SELECT * FROM clients WHERE name LIKE ? ORDER BY name";
        List<Client> clients = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + name + "%");
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
            
            logger.fine("Found " + clients.size() + " clients matching: " + name);
            return clients;
            
        } catch (SQLException e) {
            throw handleException("find clients by name", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Finds clients by contact
     */
    public List<Client> findByContact(String contact) throws DatabaseException {
        String sql = "SELECT * FROM clients WHERE contact LIKE ? ORDER BY name";
        List<Client> clients = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + contact + "%");
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
            
            return clients;
            
        } catch (SQLException e) {
            throw handleException("find clients by contact", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Counts total number of clients
     */
    public int count() throws DatabaseException {
        String sql = "SELECT COUNT(*) as total FROM clients";
        
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
            
        } catch (SQLException e) {
            throw handleException("count clients", e);
        } finally {
            closeResources(conn, stmt, rs);
        }
    }
    
    /**
     * Checks if a client exists
     */
    public boolean exists(long clientId) throws DatabaseException {
        String sql = "SELECT 1 FROM clients WHERE client_id = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, clientId);
            
            rs = pstmt.executeQuery();
            return rs.next();
            
        } catch (SQLException e) {
            throw handleException("check client exists", e);
        } finally {
            closeResources(conn, pstmt, rs);
        }
    }
    
    /**
     * Maps ResultSet row to Client object
     */
    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client(
            rs.getLong("client_id"),
            rs.getString("name"),
            rs.getString("contact"),
            rs.getString("email"),
            rs.getDate("registration_date").toLocalDate()
        );
        
        client.setNotes(rs.getString("notes"));
        
        return client;
    }
}
