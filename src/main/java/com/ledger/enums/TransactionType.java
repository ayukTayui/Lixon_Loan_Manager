package com.ledger.enums;

public enum TransactionType {
    LOAN("Loan Disbursement", true),
    PAYMENT("Payment Received", false),
    INTEREST("Interest Applied", true),
    ADJUSTMENT("Balance Adjustment", false);

    private final String displayName;
    private final boolean increasesBalance;

    TransactionType(String displayName, boolean increasesBalance) {
        this.displayName = displayName;
        this.increasesBalance = increasesBalance;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean increasesBalance() {
        return increasesBalance;
    }
}
