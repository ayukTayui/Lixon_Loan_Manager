package com.ledger.services;
import com.ledger.dao.ClientDAO;
import com.ledger.dao.DebtDAO;
import com.ledger.exceptions.*;
import com.ledger.models.Client;
import com.ledger.models.Debt;
import com.ledger.utils.IdGenerator;

import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/**
 * Service class for managing client operations.
 * Contains business logic for client management.
 */
public class ClientService {
    private static final Logger logger = Logger.getLogger(ClientService.class.getName());
    
    private final ClientDAO clientDAO;
    private final DebtDAO debtDAO;
    
    /**
     * Constructor initializing DAO dependencies
     */
    public ClientService() {
        this.clientDAO = new ClientDAO();
        this.debtDAO = new DebtDAO();
    }
    
    /**
     * Constructor with dependency injection (for testing)
     */
    public ClientService(ClientDAO clientDAO, DebtDAO debtDAO) {
        this.clientDAO = clientDAO;
        this.debtDAO = debtDAO;
    }
    
    /**
     * Creates a new client with validation
     */
    public Client createClient(String name, String contact, String email) throws DatabaseException {
        // Validate input
        validateClientInput(name, contact);
        
        // Generate unique ID
        long clientId = IdGenerator.generateClientId();
        
        // Create client object
        Client client = new Client(clientId, name, contact, email, LocalDate.now());
        
        // Save to database
        clientDAO.create(client);
        
        logger.info("Client created successfully: ID=" + clientId + ", Name=" + name);
        return client;
    }
    
    /**
     * Creates a client with notes
     */
    public Client createClient(String name, String contact, String email, String notes) 
            throws DatabaseException {
        validateClientInput(name, contact);
        
        long clientId = IdGenerator.generateClientId();
        
        Client client = new Client(clientId, name, contact, email, LocalDate.now());
        client.setNotes(notes);
        
        clientDAO.create(client);
        
        logger.info("Client created with notes: ID=" + clientId);
        return client;
    }
    
    /**
     * Retrieves a client by ID
     */
    public Client getClient(long clientId) throws DatabaseException {
        return clientDAO.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
    }
    
    /**
     * Retrieves a client with all their debts loaded
     */
    public Client getClientWithDebts(long clientId) throws DatabaseException {
        Client client = getClient(clientId);
        
        // Load debts for this client
        List<Debt> debts = debtDAO.findByClientId(clientId);
        client.setDebts(debts);
        
        logger.fine("Loaded " + debts.size() + " debts for client: " + clientId);
        return client;
    }
    
    /**
     * Updates client information
     */
    public void updateClient(long clientId, String name, String contact, String email, String notes) 
            throws DatabaseException {
        // Verify client exists
        Client client = getClient(clientId);
        
        // Validate new data
        if (name != null && !name.trim().isEmpty()) {
            validateName(name);
            client.setName(name);
        }
        
        if (contact != null && !contact.trim().isEmpty()) {
            client.setContact(contact);
        }
        
        if (email != null && !email.trim().isEmpty()) {
            validateEmail(email);
            client.setEmail(email);
        }
        
        if (notes != null) {
            client.setNotes(notes);
        }
        
        // Update in database
        clientDAO.update(client);
        
        logger.info("Client updated successfully: ID=" + clientId);
    }
    
    /**
     * Deletes a client (only if they have no active debts)
     */
    public void deleteClient(long clientId) throws DatabaseException {
        // Verify client exists
        Client client = getClient(clientId);
        
        // Check for active debts
        List<Debt> debts = debtDAO.findByClientId(clientId);
        long activeDebtCount = debts.stream()
                .filter(debt -> debt.getCurrentBalance() > 0)
                .count();
        
        if (activeDebtCount > 0) {
            throw new InvalidOperationException(
                "delete client",
                "Client has " + activeDebtCount + " active debt(s). Settle all debts before deletion."
            );
        }
        
        // Delete client (cascades to debts and transactions)
        boolean deleted = clientDAO.delete(clientId);
        
        if (deleted) {
            logger.info("Client deleted successfully: ID=" + clientId);
        } else {
            throw new ClientNotFoundException(clientId);
        }
    }
    
    /**
     * Retrieves all clients
     */
    public List<Client> getAllClients() throws DatabaseException {
        List<Client> clients = clientDAO.findAll();
        logger.info("Retrieved " + clients.size() + " clients");
        return clients;
    }
    
    /**
     * Searches clients by name
     */
    public List<Client> searchClientsByName(String name) throws DatabaseException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Search name cannot be empty");
        }
        
        List<Client> clients = clientDAO.findByName(name);
        logger.info("Found " + clients.size() + " clients matching: " + name);
        return clients;
    }
    
    /**
     * Retrieves clients registered within a date range
     */
    public List<Client> getClientsByRegistrationDateRange(LocalDate startDate, LocalDate endDate) 
            throws DatabaseException {
        if (startDate == null || endDate == null) {
            throw new InvalidInputException("Date range cannot be null");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new InvalidInputException("Start date must be before or equal to end date");
        }
        
        return clientDAO.findByRegistrationDateRange(startDate, endDate);
    }
    
    /**
     * Gets the total number of clients
     */
    public int getTotalClientCount() throws DatabaseException {
        return clientDAO.getTotalCount();
    }
    
    /**
     * Checks if a client exists
     */
    public boolean clientExists(long clientId) throws DatabaseException {
        return clientDAO.exists(clientId);
    }
    
    /**
     * Gets total outstanding debt for a specific client
     */
    public double getClientTotalOutstanding(long clientId) throws DatabaseException {
        return debtDAO.getTotalOutstandingByClient(clientId);
    }
    
    /**
     * Gets count of active debts for a client
     */
    public int getClientActiveDebtCount(long clientId) throws DatabaseException {
        List<Debt> debts = debtDAO.findByClientId(clientId);
        return (int) debts.stream()
                .filter(debt -> debt.getCurrentBalance() > 0)
                .count();
    }
    
    // ========== Validation Methods ==========
    
    /**
     * Validates client input data
     */
    private void validateClientInput(String name, String contact) {
        validateName(name);
        validateContact(contact);
    }
    
    /**
     * Validates client name
     */
    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("name", "Name cannot be empty");
        }
        
        if (name.length() > 255) {
            throw new InvalidInputException("name", "Name cannot exceed 255 characters");
        }
        
        // Only allow letters, spaces, and common punctuation
        if (!name.matches("^[a-zA-Z\\s.'-]+$")) {
            throw new InvalidInputException("name", "Name contains invalid characters");
        }
    }
    
    /**
     * Validates contact information
     */
    private void validateContact(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            throw new InvalidInputException("contact", "Contact cannot be empty");
        }
        
        if (contact.length() > 100) {
            throw new InvalidInputException("contact", "Contact cannot exceed 100 characters");
        }
    }
    
    /**
     * Validates email format
     */
    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return; // Email is optional
        }
        
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            throw new InvalidInputException("email", "Invalid email format");
        }
    }
}
