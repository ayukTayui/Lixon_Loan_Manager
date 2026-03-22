package com.ledger.exceptions;

/**
 * Exception thrown when a requested client is not found in the database.
 */
public class ClientNotFoundException extends LedgerException {
    
    private final Long clientId;
    
    /**
     * Constructs a ClientNotFoundException with a detail message.
     *
     * @param message the detail message
     */
    public ClientNotFoundException(String message) {
        super(message, "CLIENT_NOT_FOUND");
        this.clientId = null;
    }
    
    /**
     * Constructs a ClientNotFoundException for a specific client ID.
     *
     * @param message  the detail message
     * @param clientId the ID of the client that was not found
     */
    public ClientNotFoundException(String message, long clientId) {
        super(message, "CLIENT_NOT_FOUND");
        this.clientId = clientId;
    }
    
    /**
     * Constructs a ClientNotFoundException using just the client ID.
     *
     * @param clientId the ID of the client that was not found
     */
    public ClientNotFoundException(long clientId) {
        super("Client not found with ID: " + clientId, "CLIENT_NOT_FOUND");
        this.clientId = clientId;
    }
    
    /**
     * Gets the ID of the client that was not found.
     *
     * @return the client ID, or null if not specified
     */
    public Long getClientId() {
        return clientId;
    }
    
    @Override
    public String toString() {
        if (clientId != null) {
            return String.format("[CLIENT_NOT_FOUND] Client ID: %d - %s", clientId, getMessage());
        }
        return super.toString();
    }
}
