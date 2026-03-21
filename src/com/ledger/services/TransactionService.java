package com.ledger.services;

import com.ledger.dao.DebtDAO;
import com.ledger.dao.TransactionDAO;
import com.ledger.database.DatabaseConnection;
import com.ledger.enums.DebtStatus;
import com.ledger.enums.TransactionType;
import com.ledger.exceptions.DatabaseException;
import com.ledger.exceptions.InvalidInputException;
import com.ledger.exceptions.InvalidOperationException;
import com.ledger.models.Debt;
import com.ledger.models.Transaction;
import com.ledger.ui.InputValidator;
import com.ledger.utils.IdGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class TransactionService {
    private static final Logger logger = Logger.getLogger(TransactionService.class.getName());

    private final TransactionDAO transactionDAO;
    private final DebtDAO debtDAO;



    public TransactionService() {
       this(new TransactionDAO(), new DebtDAO());

    }
    public TransactionService(TransactionDAO transactionDAO, DebtDAO debtDAO) {
        if (transactionDAO == null || debtDAO == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }
        this.transactionDAO = transactionDAO;
        this.debtDAO = debtDAO;
    }



    public Transaction recordLoan(long debtId, double amount, String description)
            throws DatabaseException {
        Debt debt = debtDAO.findById(debtId);

        assertDebtAllowsBalanceIncrease(debt, "record loan");
        validateAmount(amount);


        double newBalance = debt.getCurrentBalance() + amount;
        String referenceNumber = generateReference();
        description = TransactionType.LOAN.getDisplayName();

        Transaction transaction = createTransaction(
                debtId,
                TransactionType.LOAN,
                amount,
                description,
                referenceNumber,
                newBalance
        );

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transactionDAO.create(conn, transaction);
            debtDAO.updateBalance(conn, debtId, newBalance);

            conn.commit();
            return transaction;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during record loan", e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public Transaction recordPayment(long debtId, double amount, String description)
            throws DatabaseException {
        Debt debt = debtDAO.findById(debtId);

        validateAmount(amount);

        double current = debt.getCurrentBalance();
        if (amount > current) {
            throw new com.ledger.exceptions.InvalidInputException(
                    "amount",
                    "Payment cannot exceed current balance (" + String.format("%.2f", current) + ")"
            );
        }

        double newBalance = current - amount;
        String referenceNumber = generateReference();

        Transaction transaction = createTransaction(
                debtId,
                TransactionType.PAYMENT,
                amount,
                TransactionType.PAYMENT.getDisplayName(),
                referenceNumber,
                newBalance
        );

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transactionDAO.create(conn, transaction);
            debtDAO.updateBalance(conn, debtId, newBalance);

            conn.commit();
            return transaction;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during record payment", e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    public Transaction recordInterest(long debtId, double amount, String description) throws DatabaseException {
        Debt debt = debtDAO.findById(debtId);

        assertDebtAllowsBalanceIncrease(debt, "record interest");
        validateAmount(amount);

        double newBalance = debt.getCurrentBalance() + amount;
        String referenceNumber = generateReference();

        Transaction transaction = createTransaction(
                debtId,
                TransactionType.INTEREST,
                amount,
                TransactionType.INTEREST.getDisplayName(),
                referenceNumber,
                newBalance
        );

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transactionDAO.create(conn, transaction);
            debtDAO.updateBalance(conn, debtId, newBalance);

            conn.commit();

            logger.info(String.format("Interest recorded: Debt=%d, Amount=%.2f, New Balance=%.2f",
                    debtId, amount, newBalance));

            return transaction;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during record interest", e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private Transaction createTransaction(long debtId,
                                          TransactionType type,
                                          double amount,
                                          String description,
                                          String referenceNumber,
                                          double balanceAfter) {
        long transactionId = IdGenerator.generateTransactionId();

        Transaction transaction = new Transaction(
                transactionId,
                debtId,
                type,
                amount,
                LocalDateTime.now()
        );

        transaction.setDescription(description);
        transaction.setReferenceNumber(referenceNumber);
        transaction.setBalanceAfter(balanceAfter);

        return transaction;
    }

    /**
     * Centralized implementation for any transaction that changes a debt balance.
     * This removes duplicated connection/commit/rollback logic.
     */
    private Transaction recordBalanceChangingTransaction(long debtId,
                                                         TransactionType type,
                                                         double amount,
                                                         String description,
                                                         String referenceNumber)
            throws DatabaseException {
        Debt debt = debtDAO.findById(debtId);

        double newBalance = computeNewBalance(debt.getCurrentBalance(), type, amount);

        Transaction transaction = createTransaction(
                debtId,
                type,
                amount,
                description,
                referenceNumber,
                newBalance
        );

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transactionDAO.create(conn, transaction);
            debtDAO.updateBalance(conn, debtId, newBalance);

            conn.commit();

            logger.info(String.format("%s recorded: Debt=%d, Amount=%.2f, New Balance=%.2f",
                    type.name(), debtId, amount, newBalance));

            return transaction;

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during record " + type.name().toLowerCase(), e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * SAFE delete:
     * - Soft-deletes the transaction for audit purposes.
     * - Adjusts debt balance by reversing the effect.
     * - Restriction: only allowed if this is the latest transaction for that debt,
     *   otherwise your balance history becomes inconsistent.
     */
    public void deleteTransaction(long transactionId, String reason) throws DatabaseException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidInputException("reason", "Delete reason cannot be empty");
        }

        Transaction tx = transactionDAO.findById(transactionId);
        long debtId = tx.getDebtId();

        // Verify latest transaction rule (safe behavior).
        Transaction latest = getLatestNonDeletedTransactionForDebt(debtId);
        if (latest == null) {
            throw new InvalidOperationException("delete transaction", "Debt has no transactions to delete");
        }
        if (latest.getTransactionId() != transactionId) {
            throw new InvalidOperationException(
                    "delete transaction",
                    "Only the latest transaction can be safely deleted to keep balances consistent"
            );
        }

        Debt debt = debtDAO.findById(debtId);
        double newBalance = computeBalanceAfterDeleting(debt.getCurrentBalance(), tx);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            transactionDAO.softDelete(transactionId, reason);
            debtDAO.updateBalance(conn, debtId, newBalance);

            conn.commit();

            logger.info(String.format("Transaction soft-deleted: Tx=%d, Debt=%d, New Balance=%.2f, Reason=%s",
                    transactionId, debtId, newBalance, reason));

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during delete transaction", e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    /**
     * DANGEROUS delete:
     * - Can delete ANY transaction (not just the latest).
     * - Recomputes the debt balance from remaining transactions to restore consistency.
     * - Optionally hard-deletes the row.
     *
     * WARNING: this changes historical accounting; keep it admin-only.
     */
    public void deleteTransactionDangerous(long transactionId, boolean hardDelete, String reason)
            throws DatabaseException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new InvalidInputException("reason", "Delete reason cannot be empty");
        }

        Transaction tx = transactionDAO.findById(transactionId);
        long debtId = tx.getDebtId();

        Debt debt = debtDAO.findById(debtId);

        List<Transaction> transactions = transactionDAO.findByDebtId(debtId);
        double recomputedBalance = recomputeBalanceExcludingTransaction(debt, transactions, transactionId);

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            if (hardDelete) {
                hardDeleteTransactionRow(conn, transactionId);
            } else {
                // still “dangerous” because it allows deleting non-latest, but keeps an audit trail
                transactionDAO.softDelete(transactionId, "DANGEROUS: " + reason);
            }

            debtDAO.updateBalance(conn, debtId, recomputedBalance);

            conn.commit();

            logger.warning(String.format(
                    "DANGEROUS delete executed: Tx=%d, Debt=%d, HardDelete=%s, Recomputed Balance=%.2f, Reason=%s",
                    transactionId, debtId, hardDelete, recomputedBalance, reason
            ));

        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new DatabaseException("Database error during dangerous delete transaction", e);
        } catch (DatabaseException e) {
            rollbackQuietly(conn);
            throw e;
        } finally {
            closeQuietly(conn);
        }
    }

    private double recomputeBalanceExcludingTransaction(Debt debt,
                                                        List<Transaction> transactions,
                                                        long excludedTransactionId) {
        // Ledger-first invariant:
        // Debt starts at 0.00; balance is derived from transactions only.
        double balance = 0.0;

        List<Transaction> ordered = transactions.stream()
                .filter(t -> t.getTransactionId() != excludedTransactionId)
                .sorted(Comparator.comparing(Transaction::getTransactionDate)
                        .thenComparing(Transaction::getTransactionId))
                .collect(Collectors.toList());

        for (Transaction t : ordered) {
            if (t.getType().increasesBalance()) {
                balance += t.getAmount();
            } else {
                balance -= t.getAmount();
            }
        }

        return balance;
    }

    /* HELPER METHODS */

    public String generateReference() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return LocalDate.now().format(formatter);
    }

    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidInputException("amount", "Amount must be greater than zero");
        }
        if (amount > 1_000_000_000) {
            throw new InvalidInputException("amount", "Amount exceeds maximum allowed value");
        }
    }

    private double computeNewBalance(double currentBalance, TransactionType type, double amount) {
        if (type.increasesBalance()) {
            return currentBalance + amount;
        }
        return currentBalance - amount;
    }

    private double computeBalanceAfterDeleting(double currentBalance, Transaction txToDelete) {
        // Reverse the effect:
        // - If tx increased balance, deleting it should decrease balance by amount.
        // - If tx decreased balance (PAYMENT), deleting it should increase balance by amount.
        if (txToDelete.getType().increasesBalance()) {
            return currentBalance - txToDelete.getAmount();
        }
        return currentBalance + txToDelete.getAmount();
    }

    private Transaction getLatestNonDeletedTransactionForDebt(long debtId) throws DatabaseException {
        List<Transaction> transactions = transactionDAO.findByDebtId(debtId);
        if (transactions == null || transactions.isEmpty()) {
            return null;
        }
        return transactions.stream()
                .max(Comparator.comparing(Transaction::getTransactionDate)
                        .thenComparing(Transaction::getTransactionId))
                .orElse(null);
    }


    private void hardDeleteTransactionRow(Connection conn, long transactionId) throws DatabaseException {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, transactionId);

            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                throw new InvalidOperationException("hard delete transaction", "Transaction not found: " + transactionId);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Database error during hard delete transaction", e);
        } finally {
            try {
                if (pstmt != null) pstmt.close();
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }



    private void assertDebtAllowsBalanceIncrease(Debt debt, String operation) {
        if (debt.getStatus() == DebtStatus.SETTLED || debt.getCurrentBalance() < 0 ) {
            throw new InvalidOperationException(
                    operation,
                    "Cannot increase balance: debt is settled (or has no outstanding balance)"
            );
        }
    }


    private void rollbackQuietly(Connection conn) {
        if (conn == null) return;
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // ignore rollback errors
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn == null) return;
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
            // ignore
        }
        try {
            conn.close();
        } catch (SQLException ignored) {
            // ignore
        }
    }

    /**
     private double recomputeBalanceExcludingTransaction(Debt debt,
     List<Transaction> transactions,
     long excludedTransactionId) {
     // Start from the principal amount as the base.
     double balance = debt.getPrincipalAmount();

     transactions.stream()
     .filter(t -> t.getTransactionId() != excludedTransactionId)
     .sorted(Comparator.comparing(Transaction::getTransactionDate)
     .thenComparing(Transaction::getTransactionId))
     .forEach(t -> {
     if (t.getType().increasesBalance()) {
     // Loan / Interest
     // (ADJUSTMENT behavior depends on your business rules; using enum flag here)
     // ...
     // NOTE: lambda uses captured variable; in Java we'd need a mutable holder.
     }
     });

     // Java needs a mutable holder; use a loop for clarity.
     balance = debt.getPrincipalAmount();
     transactions.stream()
     .filter(t -> t.getTransactionId() != excludedTransactionId)
     .sorted(Comparator.comparing(Transaction::getTransactionDate)
     .thenComparing(Transaction::getTransactionId))
     .forEachOrdered(t -> {
     // no-op; recompute in loop below
     });

     balance = debt.getPrincipalAmount();
     List<Transaction> ordered = transactions.stream()
     .filter(t -> t.getTransactionId() != excludedTransactionId)
     .sorted(Comparator.comparing(Transaction::getTransactionDate)
     .thenComparing(Transaction::getTransactionId)).collect(Collectors.toList());

     for (Transaction t : ordered) {
     if (t.getType().increasesBalance()) {
     balance += t.getAmount();
     } else {
     balance -= t.getAmount();
     }
     }

     return balance;
     }

     **/
}
