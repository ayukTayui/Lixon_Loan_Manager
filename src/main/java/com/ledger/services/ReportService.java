package com.ledger.services;

import com.ledger.dao.ClientDAO;
import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.enums.DebtStatus;
import com.ledger.enums.TransactionType;
import com.ledger.exceptions.DatabaseException;
import com.ledger.models.Client;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;


import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;


/**
 * Service class for generating reports and analytics.
 * Contains business logic for various reporting functions.
 */
public class ReportService {
    private static final Logger logger = Logger.getLogger(ReportService.class.getName());

    private final ClientService clientService;
    private final DebtService debtService;
    private final TransactionService transactionService;
    private final ClientDAO clientDAO;
    private final DebtDAO debtDAO;
    private final TransactionDAO transactionDAO;
    
    /**
     * Constructor initializing dependencies
     */
    public ReportService() {
        this.clientService = new ClientService();
        this.debtService = new DebtService();
        this.transactionService = new TransactionService();
        this.clientDAO = new ClientDAO();
        this.debtDAO = new DebtDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public ReportService(ClientService clientService,
                         DebtService debtService,
                         TransactionService transactionService,
                         ClientDAO clientDAO,
                         DebtDAO debtDAO,
                         TransactionDAO transactionDAO) {
        if (clientService == null || debtService == null || transactionService == null ||
            clientDAO == null || debtDAO == null || transactionDAO == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }

        this.clientService = clientService;
        this.debtService = debtService;
        this.transactionService = transactionService;
        this.clientDAO = clientDAO;
        this.debtDAO = debtDAO;
        this.transactionDAO = transactionDAO;
    }
    
    /**
     * Generates a comprehensive client statement
     */
    public ClientStatement generateClientStatement(long clientId) throws DatabaseException {
        Client client = clientService.getClientWithDebtsAndTransactions(clientId);

        ClientStatement statement = new ClientStatement();
        statement.client = client;
        statement.generatedDate = LocalDateTime.now();


        // Calculate totals
        statement.totalDebts = client.getDebts().size();
        statement.totalOutstanding = client.getTotalOutstanding();
        statement.totalLoaned = calculateTotalLoaned(client);
        statement.totalPaid = calculateTotalPaid(client);
        statement.totalInterest = calculateTotalInterest(client);

        logger.info("Generated statement for client: " + clientId);
        return statement;
    }

    /**
     * Generates a business summary report
     */
    public BusinessSummary generateBusinessSummary() throws DatabaseException {
        BusinessSummary summary = new BusinessSummary();
        summary.generatedDate = LocalDateTime.now();
        
     

      
        summary.totalDebts = debtDAO.countAll();
        summary.activeDebts = debtDAO.countActiveDebts();
        summary.settledDebts = debtDAO.countByStatus(DebtStatus.SETTLED);
        summary.overdueDebts = debtDAO.countOverdueDebts();

        // Financial statistics
        summary.totalOutstanding = debtDAO.getTotalOutstanding();

        Map<TransactionType, Double> totalsByType = transactionDAO.getTotalsByTypeAllDebts();
        summary.totalLoaned = totalsByType.getOrDefault(TransactionType.LOAN, 0.0);
        summary.totalPaid = totalsByType.getOrDefault(TransactionType.PAYMENT, 0.0);
        summary.totalInterest = totalsByType.getOrDefault(TransactionType.INTEREST, 0.0);

        // Transaction statistics
        summary.totalTransactions = transactionDAO.countAllNonDeleted();
        
        logger.info("Generated business summary report");
        return summary;
    }

    /**
     * Gets collection rate (payments / loans)
     */
    public double getCollectionRate() throws DatabaseException {
        List<Transaction> allTransactions = transactionDAO.findAll();
        
        double totalLoaned = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.LOAN)
                .mapToDouble(Transaction::getAmount)
                .sum();
        
        double totalPaid = allTransactions.stream()
                .filter(t -> t.getType() == TransactionType.PAYMENT)
                .mapToDouble(Transaction::getAmount)
                .sum();
        
        if (totalLoaned == 0) {
            return 0.0;
        }
        
        return (totalPaid / totalLoaned) * 100;
    }
    
    /**
     * Gets monthly transaction summary
     */
    public List<MonthlyTransactionSummary> getMonthlyTransactionSummary(int months) 
            throws DatabaseException {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusMonths(months);
        
        List<Transaction> transactions = transactionDAO.findByDateRange(startDate, endDate);
        
        Map<String, MonthlyTransactionSummary> monthlyMap = new HashMap<>();
        
        for (Transaction transaction : transactions) {
            String monthKey = String.format("%d-%02d", 
                    transaction.getTransactionDate().getYear(),
                    transaction.getTransactionDate().getMonthValue());
            
            MonthlyTransactionSummary summary = monthlyMap.computeIfAbsent(monthKey, 
                    k -> new MonthlyTransactionSummary(monthKey));
            
            summary.transactionCount++;
            summary.totalAmount += transaction.getAmount();
            
            if (transaction.getType() == TransactionType.LOAN) {
                summary.loansCount++;
                summary.totalLoaned += transaction.getAmount();
            } else if (transaction.getType() == TransactionType.PAYMENT) {
                summary.paymentsCount++;
                summary.totalPaid += transaction.getAmount();
            } else if (transaction.getType() == TransactionType.INTEREST) {
                summary.interestCount++;
                summary.totalInterest += transaction.getAmount();
            }
        }
        
        return new ArrayList<>(monthlyMap.values());
    }
    
    // ========== Helper Methods ==========
    
  
private double calculateTotalLoaned(Client client) throws DatabaseException {
    double total = 0;
    for (Debt debt : client.getDebts()) {
        total += debt.getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.LOAN)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }
    return total;
}
    
    // ========== Inner Classes for Report Data ==========
    
    private double calculateTotalPaid(Client client) throws DatabaseException {
        double total = 0;
        for (Debt debt : client.getDebts()) {
            total += debt.getTransactions().stream()
                    .filter(t -> t.getType() == TransactionType.PAYMENT)
                    .mapToDouble(Transaction::getAmount)
                    .sum();
        }
        return total;
    }

    private double calculateTotalInterest(Client client) throws DatabaseException {
        double total = 0;
        for (Debt debt : client.getDebts()) {
            total += debt.getTransactions().stream()
                    .filter(t -> t.getType() == TransactionType.INTEREST)
                    .mapToDouble(Transaction::getAmount)
                    .sum();
        }
        return total;
    }

    // Delete these N+1 helpers if they are no longer referenced:
    // (calculateTotalLoaned(List<Debt> ...), calculateTotalPaid(List<Debt> ...),
    //  calculateTotalInterest(List<Debt> ...))

    // ========== Inner Classes for Report Data ==========
    
    public static class ClientStatement {
        public Client client;
        public LocalDateTime generatedDate;
        public int totalDebts;
        public double totalOutstanding;
        public double totalLoaned;
        public double totalPaid;
        public double totalInterest;
    }
    
    public static class BusinessSummary {
        public LocalDateTime generatedDate;
        public int totalClients;
        public int clientsWithActiveDebts;
        public int totalDebts;
        public int activeDebts;
        public int settledDebts;
        public int overdueDebts;
        public double totalOutstanding;
        public double totalLoaned;
        public double totalPaid;
        public double totalInterest;
        public int totalTransactions;
        public List<DebtorSummary> topDebtors;
    }
    
    public static class DebtorSummary {
        public long clientId;
        public String clientName;
        public double outstandingBalance;
        public int debtCount;
    }
    
    public static class MonthlyTransactionSummary {
        public String month;
        public int transactionCount;
        public double totalAmount;
        public int loansCount;
        public double totalLoaned;
        public int paymentsCount;
        public double totalPaid;
        public int interestCount;
        public double totalInterest;
        
        public MonthlyTransactionSummary(String month) {
            this.month = month;
        }
    }
}
