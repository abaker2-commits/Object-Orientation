package vre.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import vre.model.EquipmentOption;
import vre.model.Payment;
import vre.model.Request;
import vre.model.Task;
import vre.model.TrackedItem;
import vre.model.Vendor;

/**
 * Validator checks records before they are saved. It is the single place for
 * input rules, so the screens and the storage layer don't each repeat them.
 *
 * It also blocks fields that look like a Social Security number. This app is
 * not meant to hold sensitive identifiers, and this rule protects users from
 * typing one into a notes field by mistake.
 */
public final class Validator {

    // ---------- Constants ----------
    // Matches 123-45-6789 or 9 digits in a row.
    private static final Pattern SSN_LIKE = Pattern.compile("\\b\\d{3}-?\\d{2}-?\\d{4}\\b");
    private static final int MAX_TITLE = 100;

    // Private constructor: this class only holds static methods, so no one creates one.
    private Validator() { }

    // ---------- Public checks, one per record type ----------

    public static void validate(Task t) throws ValidationException {
        List<String> p = new ArrayList<>();
        checkCommon(t, p);
        if (t.getDueDate() == null) {
            p.add("Due date is required.");
        } else if (t.getDueDate().isBefore(t.getCreatedOn())) {
            p.add("Due date can't be before the date the task was created.");
        }
        throwIfAny(p);
    }

    public static void validate(Request r) throws ValidationException {
        List<String> p = new ArrayList<>();
        checkCommon(r, p);
        if (r.getCategory() == null) p.add("Category is required.");
        throwIfAny(p);
    }

    public static void validate(Payment pay) throws ValidationException {
        List<String> p = new ArrayList<>();
        checkCommon(pay, p);
        checkMoney(pay.getExpected(), "Expected amount", p);
        if (pay.getReceived().compareTo(pay.getExpected() == null ? BigDecimal.ZERO : pay.getExpected()) > 0) {
            p.add("Amount received can't be more than the amount expected.");
        }
        throwIfAny(p);
    }

    public static void validate(Vendor v) throws ValidationException {
        List<String> p = new ArrayList<>();
        if (isBlank(v.getName())) p.add("Vendor name is required.");
        String w = v.getWebsite();
        if (!isBlank(w) && !(w.startsWith("http://") || w.startsWith("https://"))) {
            p.add("Website must start with http:// or https://.");
        }
        checkNoSsn(v.getReference(), "Reference", p);
        throwIfAny(p);
    }

    public static void validate(EquipmentOption e) throws ValidationException {
        List<String> p = new ArrayList<>();
        if (isBlank(e.getName())) p.add("Equipment name is required.");
        checkMoney(e.getEstimatedPrice(), "Estimated price", p);
        throwIfAny(p);
    }

    // ---------- Shared helper rules ----------

    /** Rules every TrackedItem shares: a title of reasonable length and no SSN-like text. */
    private static void checkCommon(TrackedItem item, List<String> p) {
        if (isBlank(item.getTitle())) {
            p.add("Title is required.");
        } else if (item.getTitle().length() > MAX_TITLE) {
            p.add("Title must be " + MAX_TITLE + " characters or fewer.");
        }
        checkNoSsn(item.getTitle(), "Title", p);
        checkNoSsn(item.getNotes(), "Notes", p);
    }

    /** Money must be present and zero or more. */
    private static void checkMoney(BigDecimal amount, String label, List<String> p) {
        if (amount == null) p.add(label + " is required.");
        else if (amount.signum() < 0) p.add(label + " can't be negative.");
    }

    private static void checkNoSsn(String text, String label, List<String> p) {
        if (text != null && SSN_LIKE.matcher(text).find()) {
            p.add(label + " looks like it contains a Social Security number. Please remove it.");
        }
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    /** Throws one exception holding every problem, or does nothing if the list is empty. */
    private static void throwIfAny(List<String> p) throws ValidationException {
        if (!p.isEmpty()) throw new ValidationException(p);
    }
}
