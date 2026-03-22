package com.ledger.models;

import com.ledger.enums.DebtStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Debt {
    private long debtId;
    private long clientId;
    private String description;
    private double principalAmount;
    private double currentBalance;
    private double interestRate;
    private LocalDate startDate;
    private LocalDate dueDate;
    private DebtStatus status;
    private List<Transaction> transactions;



    // Constructor (com.ledger-first)
    public Debt(long debtId, long clientId, String description,
                double interestRate, LocalDate startDate) {
        this.debtId = debtId;
        this.clientId = clientId;
        this.description = description;
        this.currentBalance = 0.0;
        this.interestRate = interestRate;
        this.startDate = startDate;
        this.status = DebtStatus.ACTIVE;
        this.transactions = new ArrayList<>();
    }

    /**
     * Compatibility constructor (deprecated):
     * Principal is no longer part of the Debt model.
     * Kept temporarily so existing DAO code can compile until migrated.
     */
    @Deprecated
    public Debt(long debtId, long clientId, String description, double principalAmount,
                double interestRate, LocalDate startDate) {
        this(debtId, clientId, description, interestRate, startDate);
        // principalAmount intentionally ignored (com.ledger-first invariant)
    }

    public Debt() {

    }

    // Business methods
    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
        updateBalance(transaction);
    }

    private void updateBalance(Transaction transaction) {
        if (transaction.getType().increasesBalance()) {
            this.currentBalance += transaction.getAmount();
        } else {
            this.currentBalance -= transaction.getAmount();
        }

        // Update status based on balance
        if (currentBalance <= 0) {
            this.status = DebtStatus.SETTLED;
        }
    }

    public double calculateInterest(int months) {
        return currentBalance * interestRate * months;
    }

    public double getTotalPaid() {
        return transactions.stream()
                .filter(t -> !t.getType().increasesBalance())
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalLoaned() {
        return transactions.stream()
                .filter(t -> t.getType().increasesBalance())
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    // Getters and Setters
    public long getDebtId() { return debtId; }
    public long getClientId() { return clientId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    /**
     * Compatibility getter (deprecated):
     * PrincipalAmount has been removed; opening principal is the first LOAN transaction.
     */
    @Deprecated
    public double getPrincipalAmount() { return 0.0; }

    public double getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(double currentBalance) { this.currentBalance = currentBalance; }
    public double getInterestRate() { return interestRate; }
    public void setInterestRate(double interestRate) { this.interestRate = interestRate; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public DebtStatus getStatus() { return status; }
    public void setStatus(DebtStatus status) { this.status = status; }
    public List<Transaction> getTransactions() { return new ArrayList<>(transactions); }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }


    @Override
    public String toString() {
        return String.format("Debt[ID=%d, Client=%d, Balance=%.2f, Status=%s]",
                debtId, clientId, currentBalance, status);
    }
}