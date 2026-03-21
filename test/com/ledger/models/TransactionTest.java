package com.ledger.models;

import com.ledger.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    // Test the constructor and basic getters to ensure object is created correctly
    @Test
    void shouldCreateTransactionWithCorrectValues() {
        long transactionId = 1L;
        long debtId = 100L;
        TransactionType type = TransactionType.LOAN;
        double amount = 500.0;
        LocalDateTime transactionDate = LocalDateTime.now();

        Transaction transaction = new Transaction(transactionId, debtId, type, amount, transactionDate);

        assertEquals(transactionId, transaction.getTransactionId());
        assertEquals(debtId, transaction.getDebtId());
        assertEquals(type, transaction.getType());
        assertEquals(amount, transaction.getAmount());
        assertEquals(transactionDate, transaction.getTransactionDate());
    }

    // Test setting and getting optional fields like description
    @Test
    void shouldUpdateAndGetDescription() {
        Transaction transaction = new Transaction(1L, 100L, TransactionType.PAYMENT, 200.0, LocalDateTime.now());

        String description = "Test payment";
        transaction.setDescription(description);

        assertEquals(description, transaction.getDescription());
    }

    // Test the toString method for correct formatting
    @Test
    void shouldReturnCorrectStringRepresentation() {
        LocalDateTime date = LocalDateTime.of(2023, 1, 1, 0, 0, 0);
        Transaction transaction = new Transaction(1L, 100L, TransactionType.INTEREST, 50.0, date);

        String expected = "Transaction[ID=1, Type=INTEREST, Amount=50.00, Date=2023-01-01T00:00:00]";
        assertEquals(expected, transaction.toString());
       // assertTrue(transaction.toString().contains("2023-01-01T00:00"));

    }

    @Test
    void shouldHandleZeroAmount() {
        Transaction transaction = new Transaction(
                1L,
                100L,
                TransactionType.PAYMENT,
                0.0,
                LocalDateTime.now()
        );

        assertEquals(0.0, transaction.getAmount());
    }

    @Test
    void shouldNotAllowNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, 100L, TransactionType.PAYMENT, -100.0, LocalDateTime.now());
        });
    }

}
