package com.ledger.models;

import com.ledger.enums.TransactionType;
import java.time.LocalDateTime;

public class Transaction {
    private final long transactionId;
    private final long debtId;
    private final TransactionType type;
    private final double amount;
    private final LocalDateTime transactionDate;
    private String description;
    private String referenceNumber;
    private double balanceAfter;

    // Constructor
    public Transaction(long transactionId, long debtId, TransactionType type,
                       double amount, LocalDateTime transactionDate) {
        this.transactionId = transactionId;
        this.debtId = debtId;
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    // Getters and Setters
    public long getTransactionId() { return transactionId; }
    public long getDebtId() { return debtId; }
    public TransactionType getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    public double getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(double balanceAfter) { this.balanceAfter = balanceAfter; }

    @Override
    public String toString() {
        return String.format("Transaction[ID=%d, Type=%s, Amount=%.2f, Date=%s]",
                transactionId, type, amount, transactionDate);
    }
}