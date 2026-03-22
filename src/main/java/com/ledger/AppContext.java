package com.ledger;

import com.ledger.dao.ClientDAO;
import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.services.ClientService;
import com.ledger.services.DebtService;
import com.ledger.services.InterestService;
import com.ledger.services.ReportService;
import com.ledger.services.TransactionService;

/**
 * Composition root for the application.
 * Creates and wires DAOs/Services once, then reuses them.
 */
public class AppContext {

    // DAOs (shared single instances)
    public final ClientDAO clientDAO;
    public final DebtDAO debtDAO;
    public final TransactionDAO transactionDAO;

    // Services (shared single instances)
    public final ClientService clientService;
    public final DebtService debtService;
    public final TransactionService transactionService;
    public final InterestService interestService;
    public final ReportService reportService;

    public AppContext() {
        this.clientDAO = new ClientDAO();
        this.debtDAO = new DebtDAO();
        this.transactionDAO = new TransactionDAO();

        this.clientService = new ClientService(clientDAO, debtDAO);
        this.debtService = new DebtService(debtDAO, clientDAO, transactionDAO);
        this.transactionService = new TransactionService(transactionDAO, debtDAO);

        this.interestService = new InterestService(debtService, transactionService, debtDAO);
        this.reportService = new ReportService(
                clientService,
                debtService,
                transactionService,
                clientDAO,
                debtDAO,
                transactionDAO
        );
    }
}
