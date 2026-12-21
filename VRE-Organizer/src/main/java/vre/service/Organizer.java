package vre.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import vre.model.EquipmentOption;
import vre.model.Payment;
import vre.model.Request;
import vre.model.Task;
import vre.model.TrackedItem;
import vre.model.Vendor;

/**
 * Organizer is the "front desk" of the app. The screens never touch the lists
 * directly. They ask the Organizer to add, find, remove, or summarize records.
 *
 * Every add goes through the Validator first, so bad data never gets into the lists.
 * The Organizer also builds the Dashboard view: one sorted list of everything
 * that needs attention, no matter which kind of item it is (polymorphism).
 *
 * Saving and loading will be handled by CsvDataStore. The Organizer only keeps
 * the data in memory, which keeps this class easy to test.
 */
public class Organizer {

    // ---------- The record lists ----------
    // Each list is private. Outside code gets read-only copies through the getters.
    private final List<Task> tasks = new ArrayList<>();
    private final List<Request> requests = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<Vendor> vendors = new ArrayList<>();
    private final List<EquipmentOption> equipment = new ArrayList<>();

    // ---------- ID counters ----------
    // Remembers the last number used for each prefix, so IDs look like T-0001, R-0001, and so on.
    private final Map<String, Integer> lastIdNumber = new HashMap<>();

    // Prefixes for each record type, kept in one place.
    public static final String TASK_PREFIX = "T";
    public static final String REQUEST_PREFIX = "R";
    public static final String PAYMENT_PREFIX = "P";
    public static final String VENDOR_PREFIX = "V";
    public static final String EQUIPMENT_PREFIX = "E";

    // Reminder and deadline settings, kept in one place so they are easy to change.
    // New deadlines default to 30 days out. Reminders start 5 days before, then 1 day before.
    public static final int DEFAULT_CHECKIN_DAYS = 30;
    public static final int FIRST_REMINDER_DAYS = 5;
    public static final int SECOND_REMINDER_DAYS = 1;

    // =====================================================================
    // ID creation
    // =====================================================================

    /**
     * Returns the next unused ID for a prefix, such as "T-0003".
     * The screens call this before creating a new record.
     */
    public String nextId(String prefix) {
        int next = lastIdNumber.getOrDefault(prefix, 0) + 1;
        lastIdNumber.put(prefix, next);
        return String.format("%s-%04d", prefix, next);
    }

    /**
     * Keeps the counter ahead of any ID that already exists.
     * This matters when records are loaded from a file, so a new record
     * never reuses an old ID.
     */
    private void noteExistingId(String id) {
        int dash = id.lastIndexOf('-');
        if (dash < 1) return;                       // not in PREFIX-NUMBER form, nothing to track
        String prefix = id.substring(0, dash);
        try {
            int number = Integer.parseInt(id.substring(dash + 1));
            lastIdNumber.merge(prefix, number, Math::max);
        } catch (NumberFormatException ignored) {
            // The part after the dash isn't a number. That is allowed, it just isn't counted.
        }
    }

    // =====================================================================
    // Adding records (validate first, then check for a duplicate ID, then add)
    // =====================================================================

    public void addTask(Task t) throws ValidationException {
        Validator.validate(t);
        requireNewId(t.getId(), findTask(t.getId()).isPresent());
        tasks.add(t);
        noteExistingId(t.getId());
    }

    public void addRequest(Request r) throws ValidationException {
        Validator.validate(r);
        requireNewId(r.getId(), findRequest(r.getId()).isPresent());
        requests.add(r);
        noteExistingId(r.getId());
    }

    /**
     * Adds a payment. If the payment names a request, that request must already exist.
     * This keeps the link between a payment and its request from pointing at nothing.
     */
    public void addPayment(Payment p) throws ValidationException {
        Validator.validate(p);
        requireNewId(p.getId(), findPayment(p.getId()).isPresent());
        if (p.getRequestId() != null && findRequest(p.getRequestId()).isEmpty()) {
            throw new ValidationException(List.of("Payment links to request " + p.getRequestId() + ", which doesn't exist."));
        }
        payments.add(p);
        noteExistingId(p.getId());
    }

    public void addVendor(Vendor v) throws ValidationException {
        Validator.validate(v);
        requireNewId(v.getId(), findVendor(v.getId()).isPresent());
        vendors.add(v);
        noteExistingId(v.getId());
    }

    /** Adds an equipment option. If it names a vendor, that vendor must already exist. */
    public void addEquipment(EquipmentOption e) throws ValidationException {
        Validator.validate(e);
        requireNewId(e.getId(), findEquipment(e.getId()).isPresent());
        if (e.getVendorId() != null && findVendor(e.getVendorId()).isEmpty()) {
            throw new ValidationException(List.of("Equipment links to vendor " + e.getVendorId() + ", which doesn't exist."));
        }
        equipment.add(e);
        noteExistingId(e.getId());
    }

    /** Stops two records from sharing an ID. */
    private static void requireNewId(String id, boolean alreadyUsed) throws ValidationException {
        if (alreadyUsed) throw new ValidationException(List.of("ID " + id + " is already in use."));
    }

    // =====================================================================
    // Finding records by ID
    // Optional means "maybe there, maybe not," so callers must handle the missing case.
    // =====================================================================

    public Optional<Task> findTask(String id) { return findById(tasks, id); }
    public Optional<Request> findRequest(String id) { return findById(requests, id); }
    public Optional<Payment> findPayment(String id) { return findById(payments, id); }

    public Optional<Vendor> findVendor(String id) {
        return vendors.stream().filter(v -> v.getId().equals(id)).findFirst();
    }

    public Optional<EquipmentOption> findEquipment(String id) {
        return equipment.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    /** One search method that works for any list of TrackedItem subclasses (generics). */
    private static <T extends TrackedItem> Optional<T> findById(List<T> list, String id) {
        return list.stream().filter(item -> item.getId().equals(id)).findFirst();
    }

    // =====================================================================
    // Removing records
    // =====================================================================

    public boolean removeTask(String id) { return tasks.removeIf(t -> t.getId().equals(id)); }
    public boolean removePayment(String id) { return payments.removeIf(p -> p.getId().equals(id)); }
    public boolean removeEquipment(String id) { return equipment.removeIf(e -> e.getId().equals(id)); }

    /**
     * Removes a request only if no payment still points to it.
     * Returns false if the request wasn't found.
     */
    public boolean removeRequest(String id) throws ValidationException {
        if (!paymentsForRequest(id).isEmpty()) {
            throw new ValidationException(List.of("Remove or relink the payments for request " + id + " first."));
        }
        return requests.removeIf(r -> r.getId().equals(id));
    }

    /** Removes a vendor only if no equipment option still points to it. */
    public boolean removeVendor(String id) throws ValidationException {
        boolean inUse = equipment.stream().anyMatch(e -> id.equals(e.getVendorId()));
        if (inUse) {
            throw new ValidationException(List.of("Remove or relink the equipment for vendor " + id + " first."));
        }
        return vendors.removeIf(v -> v.getId().equals(id));
    }

    // =====================================================================
    // Dashboard and summaries
    // =====================================================================

    /**
     * Every task, request, and payment that still has something pending,
     * sorted by next action date so the most urgent item is first.
     * The list holds TrackedItem, so the Dashboard doesn't care which kind each one is.
     */
    public List<TrackedItem> getDashboard() {
        List<TrackedItem> all = new ArrayList<>();
        all.addAll(tasks);
        all.addAll(requests);
        all.addAll(payments);
        all.removeIf(item -> item.getNextActionDate() == null);          // nothing pending
        all.sort(Comparator.comparing(TrackedItem::getNextActionDate)
                           .thenComparing(TrackedItem::getTitle));        // ties sorted by title
        return all;
    }

    /** Only the pending items whose next action date has already passed. */
    public List<TrackedItem> getOverdue(LocalDate today) {
        List<TrackedItem> result = new ArrayList<>();
        for (TrackedItem item : getDashboard()) {
            if (item.isOverdue(today)) result.add(item);
        }
        return result;
    }

    /** Pending items due from today through the next given number of days. */
    public List<TrackedItem> getComingUp(LocalDate today, int days) {
        LocalDate last = today.plusDays(days);
        List<TrackedItem> result = new ArrayList<>();
        for (TrackedItem item : getDashboard()) {
            LocalDate d = item.getNextActionDate();
            if (!d.isBefore(today) && !d.isAfter(last)) result.add(item);
        }
        return result;
    }

    /**
     * Pending items due from today through the first reminder window (5 days).
     * Overdue items are not included, since they have their own list.
     */
    public List<TrackedItem> getReminders(LocalDate today) {
        return getComingUp(today, FIRST_REMINDER_DAYS);
    }

    /** All payments linked to one request. */
    public List<Payment> paymentsForRequest(String requestId) {
        List<Payment> result = new ArrayList<>();
        for (Payment p : payments) {
            if (requestId.equals(p.getRequestId())) result.add(p);
        }
        return result;
    }

    /** The total still owed across every payment. Shown on the Dashboard. */
    public BigDecimal getTotalOutstanding() {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : payments) total = total.add(p.getBalance());
        return total;
    }

    // =====================================================================
    // Read-only views for the screens and for CsvDataStore
    // =====================================================================

    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }
    public List<Request> getRequests() { return Collections.unmodifiableList(requests); }
    public List<Payment> getPayments() { return Collections.unmodifiableList(payments); }
    public List<Vendor> getVendors() { return Collections.unmodifiableList(vendors); }
    public List<EquipmentOption> getEquipment() { return Collections.unmodifiableList(equipment); }
}
