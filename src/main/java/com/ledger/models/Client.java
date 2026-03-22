package com.ledger.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Client {
    private final long clientId;
    private String name;
    private String contact;
    private String email;
    private final LocalDate registrationDate;
    private String notes;
    private List<Debt> debts;

    // Constructor
    public Client(long clientId, String name, String contact, String email, LocalDate registrationDate) {
        this.clientId = clientId;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.registrationDate = registrationDate;
        this.debts = new ArrayList<>();
    }

    // Business methods
    public void addDebt(Debt debt) {
        this.debts.add(debt);
    }

    public double getTotalOutstanding() {
        return debts.stream()
                .mapToDouble(Debt::getCurrentBalance)
                .sum();
    }
    
    public List<Debt> getActiveDebts() {
        return debts.stream()
                .filter(debt -> debt.getCurrentBalance() > 0)
                .collect(Collectors.toList());
    }

    // Getters and Setters
    public long getClientId() { return clientId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<Debt> getDebts() { return new ArrayList<>(debts); }
    public void setDebts(List<Debt> debts) { this.debts = debts; }

    @Override
    public String toString() {
        return String.format("Client[ID=%d, Name=%s, Outstanding=%.2f]",
                clientId, name, getTotalOutstanding());
    }
}