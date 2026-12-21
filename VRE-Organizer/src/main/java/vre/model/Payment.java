package vre.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A Payment is money the student expects, such as a reimbursement for supplies.
 * The balance is always calculated from expected minus received, never typed in,
 * so it can't drift out of date. Money uses BigDecimal so cents stay exact.
 */
public class Payment extends TrackedItem {

    // ---------- Payment fields ----------
    private String requestId;          // the request this payment belongs to, if any
    private BigDecimal expected;
    private BigDecimal received;
    private LocalDate expectedBy;
    private LocalDate lastReceivedOn;

    // ---------- Constructor ----------
    // Nothing has been received yet when a payment is first recorded.
    public Payment(String id, String title, LocalDate createdOn, BigDecimal expected, LocalDate expectedBy) {
        super(id, title, createdOn);
        this.expected = expected;
        this.expectedBy = expectedBy;
        this.received = BigDecimal.ZERO;
    }

    // ---------- Behavior ----------

    /** Adds money received to the running total. Partial payments are allowed. */
    public void recordReceived(BigDecimal amount, LocalDate date) {
        this.received = this.received.add(amount);
        this.lastReceivedOn = date;
    }

    /** What is still owed. Never below zero. */
    public BigDecimal getBalance() {
        BigDecimal b = expected.subtract(received);
        return b.signum() < 0 ? BigDecimal.ZERO : b;
    }

    /** Paid in full once the balance reaches zero. */
    public boolean isPaidInFull() {
        return getBalance().signum() == 0;
    }

    /** The next action is the expected-by date, until the payment is complete. */
    @Override
    public LocalDate getNextActionDate() {
        return isPaidInFull() ? null : expectedBy;
    }

    @Override
    public String getSummaryLine() {
        return "Payment: " + getTitle() + " ($" + getBalance() + " still owed)";
    }

    // ---------- Exportable ----------
    // A payment exports the money side: expected, received, and the balance left.
    @Override
    public String getExportLabel() { return "Payment"; }

    @Override
    public String toCsvLine() {
        return Exportable.csv(getId(), getTitle(), expected, received, getBalance(), expectedBy);
    }

    // ---------- Getters and setters ----------
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public BigDecimal getExpected() { return expected; }
    public void setExpected(BigDecimal expected) { this.expected = expected; }
    public BigDecimal getReceived() { return received; }
    public LocalDate getExpectedBy() { return expectedBy; }
    public void setExpectedBy(LocalDate expectedBy) { this.expectedBy = expectedBy; }
    public LocalDate getLastReceivedOn() { return lastReceivedOn; }
}
