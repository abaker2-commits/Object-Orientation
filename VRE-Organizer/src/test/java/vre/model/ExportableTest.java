package vre.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Tests for the Exportable interface and each class that uses it. */
class ExportableTest {

    // A fixed "today" keeps the tests from depending on the real date.
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);

    @Test
    void taskExportsItsOwnFields() {
        Task t = new Task("T1", "Report", TODAY, TODAY.plusDays(7));
        assertEquals("Task,T1,Report,2026-12-28,TO_DO,", t.toExportRow());
    }

    @Test
    void paymentExportsTheBalance() {
        Payment p = new Payment("P1", "Supplies", TODAY, new BigDecimal("250.00"), TODAY.plusDays(10));
        p.recordReceived(new BigDecimal("100.00"), TODAY);
        assertTrue(p.toCsvLine().contains("150.00"));
        assertEquals("Payment", p.getExportLabel());
    }

    @Test
    void vendorIsExportableButNotTracked() {
        Vendor v = new Vendor("V1", "Bookstore", "example.edu");
        // A vendor can be stored as an Exportable even though it is not a TrackedItem.
        Exportable e = v;
        assertFalse(e instanceof TrackedItem);
        assertEquals("Vendor,V1,Bookstore,example.edu,NOT_VERIFIED,", e.toExportRow());
    }

    @Test
    void mixedListUsesEachClassVersion() {
        List<Exportable> records = List.of(
                new Task("T1", "Report", TODAY, TODAY),
                new Request("R1", "Laptop", TODAY, RequestCategory.EQUIPMENT),
                new EquipmentOption("E1", "Laptop", "Computer", new BigDecimal("899.99"), TODAY));
        assertTrue(records.get(0).toExportRow().startsWith("Task,"));
        assertTrue(records.get(1).toExportRow().startsWith("Request,"));
        assertTrue(records.get(2).toExportRow().startsWith("Equipment,"));
    }

    @Test
    void csvHelperQuotesCommasAndBlanksNulls() {
        assertEquals("a,\"b, c\",", Exportable.csv("a", "b, c", null));
    }
}
