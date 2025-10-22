package com.ledger.entities;

import java.time.LocalDate;
import java.util.List;

public class Debt {
    private final long debtId;
    private final long clientId;  // Reference to parent client
    private String description;  // "Personal Loan", "Business Loan", etc.
    private float principalAmount;  // Original loan amount
    private float currentBalance;
    private float interestRate;
    private LocalDate startDate;
    private LocalDate dueDate;  // Optional
    private DebtStatus status;  // ACTIVE, SETTLED, DEFAULTED
    private final List<Transaction> transactions;

    public Debt(long debtId, long clientId, List<Transaction> transactions) {
        this.debtId = debtId;
        this.clientId = clientId;
        this.transactions = transactions;
    }

    // Business methods
    public void addTransaction(Transaction transaction)
    public void removeTransaction(Transaction transaction)
    public float calculateInterest(int months)
    public void applyPayment(float amount)
    public void applyLoan(float amount)
    public float getTotalPaid()
    public float getTotalLoaned()
}