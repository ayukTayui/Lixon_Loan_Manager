package com.ledger.entities;

import java.util.ArrayList;
import java.util.List;

public class Debtor {
    private String name;
    private String contact;
    private float debtAmount;
    private final long debtorId;
    private final List<Transaction> transactions;
    private float interestRate; // Annual interest rate (e.g., 0.05 for 5%)

    public Debtor(String name, String contact, float debtAmount, long debtorId,float interestRate, List<Transaction> transactions) {
        this.name = name;
        this.contact = contact;
        this.debtAmount = debtAmount;
        this.debtorId = debtorId;
        this.transactions = transactions;
        this.interestRate = interestRate;
    }

    public float getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(float interestRate) {
        
        this.interestRate = interestRate;
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }

    public void removeTransaction(Transaction transaction) {
        transactions.remove(transaction);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {this.name = name;}

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public float getDebtAmount() {
        return debtAmount;
    }

    public long getDebtorId() {
        return debtorId;
    }

    public void setDebtAmount(float deptAmount) {
    this.debtAmount = deptAmount;
    }

    @Override
    public String toString() {
        return "Debtor{" +
                "name='" + name + '\'' +
                ", contact='" + contact + '\'' +
                ", debtAmount=" + debtAmount +
                ", debtorId=" + debtorId +
                ", transactions=" + transactions +
                ", InterestRate=" + interestRate +
                '}';
    }



}
