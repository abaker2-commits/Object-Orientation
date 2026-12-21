package vre.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import vre.model.EquipmentOption;
import vre.model.Payment;
import vre.model.Request;
import vre.model.RequestCategory;
import vre.model.Task;
import vre.model.Vendor;

/** Tests for Validator: good records pass, bad records report every problem. */
class ValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    @Test
    void validTaskPasses() {
        assertDoesNotThrow(() -> Validator.validate(new Task("T1", "Progress report", TODAY, TODAY.plusDays(7))));
    }

    @Test
    void blankTitleAndEarlyDueDateAreBothReported() {
        Task t = new Task("T1", "  ", TODAY, TODAY.minusDays(1));
        ValidationException ex = assertThrows(ValidationException.class, () -> Validator.validate(t));
        assertEquals(2, ex.getProblems().size());
    }

    @Test
    void ssnInNotesIsBlocked() {
        Task t = new Task("T1", "Form", TODAY, TODAY.plusDays(3));
        t.setNotes("my number is 123-45-6789");
        ValidationException ex = assertThrows(ValidationException.class, () -> Validator.validate(t));
        assertTrue(ex.getProblems().get(0).contains("Social Security"));
    }

    @Test
    void requestNeedsCategory() {
        Request r = new Request("R1", "Tutoring", TODAY, null);
        assertThrows(ValidationException.class, () -> Validator.validate(r));
    }

    @Test
    void negativePaymentIsRejected() {
        Payment p = new Payment("P1", "Refund", TODAY, new BigDecimal("-5.00"), TODAY);
        assertThrows(ValidationException.class, () -> Validator.validate(p));
    }

    @Test
    void overpaymentIsRejected() {
        Payment p = new Payment("P1", "Refund", TODAY, new BigDecimal("20.00"), TODAY);
        p.recordReceived(new BigDecimal("25.00"), TODAY);
        assertThrows(ValidationException.class, () -> Validator.validate(p));
    }

    @Test
    void vendorWebsiteMustBeAUrl() {
        Vendor v = new Vendor("V1", "Store", "example.com");
        assertThrows(ValidationException.class, () -> Validator.validate(v));
    }

    @Test
    void equipmentNeedsNameAndPrice() {
        EquipmentOption e = new EquipmentOption("E1", "", "Computer", null, TODAY);
        ValidationException ex = assertThrows(ValidationException.class, () -> Validator.validate(e));
        assertEquals(2, ex.getProblems().size());
    }
}
