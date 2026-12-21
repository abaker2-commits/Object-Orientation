package vre.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import vre.model.EquipmentOption;
import vre.model.FollowUp;
import vre.model.Payment;
import vre.model.Request;
import vre.model.RequestCategory;
import vre.model.Task;
import vre.model.TrackedItem;
import vre.model.Vendor;

/** Tests for Organizer: adding, IDs, links between records, and the Dashboard. */
class OrganizerTest {

    // A fixed "today" keeps results the same no matter when the tests run.
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);
    private Organizer org;

    // ---------- Fresh Organizer before every test, so tests can't affect each other ----------
    @BeforeEach
    void setUp() {
        org = new Organizer();
    }

    // ---------- IDs ----------

    @Test
    void idsCountUpPerPrefix() {
        assertEquals("T-0001", org.nextId(Organizer.TASK_PREFIX));
        assertEquals("T-0002", org.nextId(Organizer.TASK_PREFIX));
        assertEquals("R-0001", org.nextId(Organizer.REQUEST_PREFIX));
    }

    @Test
    void loadedIdsPushTheCounterForward() throws ValidationException {
        org.addTask(new Task("T-0007", "Loaded from file", TODAY, TODAY.plusDays(1)));
        assertEquals("T-0008", org.nextId(Organizer.TASK_PREFIX));
    }

    @Test
    void duplicateIdIsRejected() throws ValidationException {
        org.addTask(new Task("T-0001", "First", TODAY, TODAY.plusDays(1)));
        assertThrows(ValidationException.class,
            () -> org.addTask(new Task("T-0001", "Second", TODAY, TODAY.plusDays(2))));
        assertEquals(1, org.getTasks().size());
    }

    // ---------- Validation on add ----------

    @Test
    void invalidRecordIsNotAdded() {
        Task bad = new Task("T-0001", "", TODAY, TODAY.plusDays(1));
        assertThrows(ValidationException.class, () -> org.addTask(bad));
        assertTrue(org.getTasks().isEmpty());
    }

    // ---------- Links between records ----------

    @Test
    void paymentMustLinkToExistingRequest() {
        Payment p = new Payment("P-0001", "Refund", TODAY, new BigDecimal("40.00"), TODAY.plusDays(10));
        p.setRequestId("R-9999");
        assertThrows(ValidationException.class, () -> org.addPayment(p));
    }

    @Test
    void requestWithPaymentsCannotBeRemoved() throws ValidationException {
        org.addRequest(new Request("R-0001", "Supplies", TODAY, RequestCategory.SUPPLIES));
        Payment p = new Payment("P-0001", "Supplies refund", TODAY, new BigDecimal("40.00"), TODAY.plusDays(10));
        p.setRequestId("R-0001");
        org.addPayment(p);
        assertThrows(ValidationException.class, () -> org.removeRequest("R-0001"));
        assertTrue(org.findRequest("R-0001").isPresent());
    }

    @Test
    void vendorInUseCannotBeRemoved() throws ValidationException {
        org.addVendor(new Vendor("V-0001", "Sample Store", "https://example.com"));
        EquipmentOption e = new EquipmentOption("E-0001", "Laptop", "Computer", new BigDecimal("899.00"), TODAY);
        e.setVendorId("V-0001");
        org.addEquipment(e);
        assertThrows(ValidationException.class, () -> org.removeVendor("V-0001"));
    }

    // ---------- Dashboard ----------

    @Test
    void dashboardMixesTypesSortedByDate() throws ValidationException {
        org.addTask(new Task("T-0001", "Later task", TODAY, TODAY.plusDays(9)));
        org.addPayment(new Payment("P-0001", "Refund", TODAY, new BigDecimal("40.00"), TODAY.plusDays(3)));
        Request r = new Request("R-0001", "Laptop", TODAY, RequestCategory.EQUIPMENT);
        r.addFollowUp(new FollowUp(TODAY, "Counselor", "Sent quote", TODAY.plusDays(1)));
        org.addRequest(r);

        List<TrackedItem> dash = org.getDashboard();
        assertEquals(List.of("R-0001", "P-0001", "T-0001"),
                     dash.stream().map(TrackedItem::getId).toList());
    }

    @Test
    void finishedItemsLeaveTheDashboard() throws ValidationException {
        Task t = new Task("T-0001", "Done task", TODAY, TODAY.plusDays(1));
        org.addTask(t);
        t.markComplete(TODAY);
        assertTrue(org.getDashboard().isEmpty());
    }

    @Test
    void overdueAndComingUpAreSeparated() throws ValidationException {
        org.addTask(new Task("T-0001", "Past due", TODAY.minusDays(10), TODAY.minusDays(2)));
        org.addTask(new Task("T-0002", "This week", TODAY, TODAY.plusDays(5)));
        org.addTask(new Task("T-0003", "Next month", TODAY, TODAY.plusDays(30)));

        assertEquals(List.of("T-0001"), org.getOverdue(TODAY).stream().map(TrackedItem::getId).toList());
        assertEquals(List.of("T-0002"), org.getComingUp(TODAY, 7).stream().map(TrackedItem::getId).toList());
    }

    @Test
    void totalOutstandingAddsEveryBalance() throws ValidationException {
        Payment a = new Payment("P-0001", "A", TODAY, new BigDecimal("100.00"), TODAY);
        Payment b = new Payment("P-0002", "B", TODAY, new BigDecimal("50.50"), TODAY);
        a.recordReceived(new BigDecimal("25.00"), TODAY);
        org.addPayment(a);
        org.addPayment(b);
        assertEquals(new BigDecimal("125.50"), org.getTotalOutstanding());
    }

    @Test
    void listsCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class,
            () -> org.getTasks().add(new Task("T-0001", "Sneaky", TODAY, TODAY)));
    }

    // ---------- Reminders ----------

    @Test
    void remindersCoverTodayThroughFiveDaysOnly() throws ValidationException {
        org.addTask(new Task("T-0001", "Late", TODAY.minusDays(10), TODAY.minusDays(1)));   // overdue, not a reminder
        org.addTask(new Task("T-0002", "Tomorrow", TODAY, TODAY.plusDays(1)));               // 1-day reminder
        org.addTask(new Task("T-0003", "Five days", TODAY, TODAY.plusDays(5)));              // 5-day reminder
        org.addTask(new Task("T-0004", "Later", TODAY, TODAY.plusDays(Organizer.DEFAULT_CHECKIN_DAYS)));
        List<TrackedItem> r = org.getReminders(TODAY);
        assertEquals(2, r.size());
        assertEquals("T-0002", r.get(0).getId());
        assertEquals("T-0003", r.get(1).getId());
    }
}
