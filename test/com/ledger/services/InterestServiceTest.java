package com.ledger.services;

import com.ledger.models.Debt;
import com.ledger.dao.DebtDAO;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InterestServiceTest {

    @Test
    void shouldCalculateInterestCorrectly() throws Exception {
        // Fake Debt
        Debt fakeDebt = new Debt();
        fakeDebt.setCurrentBalance(1000.0);
        fakeDebt.setInterestRate(0.1); // 10%

        // Fake DebtService
        DebtService fakeDebtService = new DebtService() {
            @Override
            public Debt getDebt(long debtId) {
                return fakeDebt;
            }
        };

        // Dummy dependencies (not used here)
        TransactionService transactionService = new TransactionService();
        DebtDAO debtDAO = new DebtDAO();

        // Inject fake service
        InterestService service = new InterestService(
                fakeDebtService,
                transactionService,
                debtDAO
        );

        double result = service.calculateInterest(1L, 2);

        // 1000 * 0.1 * 2 = 200
        assertEquals(200.0, result);
    }

    @Test
    void shouldThrowExceptionForInvalidMonths() {
        DebtService fakeDebtService = new DebtService() {
            @Override
            public Debt getDebt(long debtId) {
                Debt debt = new Debt();
                debt.setCurrentBalance(1000.0);
                debt.setInterestRate(0.1);
                return debt;
            }
        };

        InterestService service = new InterestService(
                fakeDebtService,
                new TransactionService(),
                new DebtDAO()
        );

        assertThrows(RuntimeException.class, () -> {
            service.calculateInterest(1L, 0);
        });
    }
    @Test
    void shouldCalculateInterestBreakdownCorrectly() throws Exception {
        // Fake Debt
        Debt fakeDebt = new Debt();
        fakeDebt.setCurrentBalance(1000.0);
        fakeDebt.setInterestRate(0.1); // 10%

        // Fake DebtService
        DebtService fakeDebtService = new DebtService() {
            @Override
            public Debt getDebt(long debtId) {
                return fakeDebt;
            }
        };

        InterestService service = new InterestService(
                fakeDebtService,
                new TransactionService(),
                new DebtDAO()
        );

        double[] result = service.calculateInterestBreakdown(1L, 3);

        // Expected:
        // Month 1: 1000 * 0.1 = 100
        // Month 2: 1100 * 0.1 = 110
        // Month 3: 1210 * 0.1 = 121

        assertEquals(3, result.length);
        assertEquals(100.0, result[0]);
        assertEquals(110.0, result[1]);
        assertEquals(121.0, result[2]);
    }

}
