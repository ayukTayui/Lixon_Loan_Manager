package com.ledger.entities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class Ledger {
    private final Map<Long, Debtor> debtors;
    private final List<Transaction> transactions;

    public Ledger(){
        debtors = new HashMap<>();
        transactions = new ArrayList<>();
    }

    // Simple getters - return defensive copies
    public List<Debtor> getDebtors() {
        return new ArrayList<>(debtors.values());
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    // Basic CRUD operations only
    public void addDebtor(Debtor debtor) {
        debtors.put(debtor.getDebtorId(), debtor);
        System.out.println("Debtor added: " + debtor.toString());
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public Optional<Debtor> getDebtorById(long debtorId) {
        return Optional.ofNullable(debtors.get(debtorId));
    }

    public boolean debtorExists(long debtorId) {
        return debtors.containsKey(debtorId);
    }

    public void removeTransaction(long transactionId) {
         boolean removed = transactions.removeIf(t ->
                 t.getTransactionId() == transactionId);
         if (!removed) {
             System.out.println("Error: Transaction with ID " + transactionId + " not found.");
         }
    else
    {
        System.out.println("Transaction with ID " + transactionId + " removed.");}
    }

    @Override
    public String toString() {
        return "Ledger{" +
                "debtors=" + debtors.size() +
                ", transactions=" + transactions.size() +
                '}';
    }
}
