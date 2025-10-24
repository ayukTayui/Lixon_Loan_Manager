package com.ledger.enums;

public enum DebtStatus {
    ACTIVE("Active"),
    SETTLED("Settled"),
    OVERDUE("Overdue"),
    DEFAULTED("Defaulted");

    private final String displayName;

    DebtStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}