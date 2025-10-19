package com.ledger.entities;

import java.time.LocalDate;

public class Transaction {
    private final long transactionId;
    private final long debtorId;
    private final LocalDate transactionDate;
    private final float amount;
    private final String transactionType;

    public Transaction(long transactionId, long debtorId, LocalDate transactionDate, float amount, String transactionType) {
        this.transactionId = transactionId;
        this.debtorId = debtorId;
        this.transactionDate = transactionDate;
        this.amount = amount;
        this.transactionType = transactionType;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public long getDebtorId() {
        return debtorId;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public float getAmount() {
        return amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", debtorId=" + debtorId +
                ", transactionDate=" + transactionDate +
                ", amount=" + amount +
                ", transactionType='" + transactionType + '\'' +
                '}';
    }
}
