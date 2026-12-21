package vre.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests for Payment: balances, partial payments, and overdue logic. */
class PaymentTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    private Payment newPayment() {
        return new Payment("P1", "Supplies reimbursement", TODAY.minusDays(30),
                new BigDecimal("125.50"), TODAY.minusDays(1));
    }

    @Test
    void balanceStartsAtExpectedAmount() {
        assertEquals(new BigDecimal("125.50"), newPayment().getBalance());
    }

    @Test
    void partialPaymentLowersBalance() {
        Payment p = newPayment();
        p.recordReceived(new BigDecimal("50.25"), TODAY);
        assertEquals(new BigDecimal("75.25"), p.getBalance());
        assertFalse(p.isPaidInFull());
        assertTrue(p.isOverdue(TODAY));
    }

    @Test
    void fullPaymentClearsBalanceAndOverdue() {
        Payment p = newPayment();
        p.recordReceived(new BigDecimal("125.50"), TODAY);
        assertTrue(p.isPaidInFull());
        assertNull(p.getNextActionDate());
        assertFalse(p.isOverdue(TODAY));
    }
}
