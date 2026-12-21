package vre.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JOptionPane;

import vre.model.FollowUp;
import vre.model.Payment;
import vre.model.Request;
import vre.model.RequestCategory;
import vre.model.Task;
import vre.model.TrackedItem;
import vre.service.Organizer;
import vre.service.ValidationException;

/**
 * App is the starting point for the VR&E Student Veteran Organizer.
 * It shows a simple menu with JOptionPane dialogs so a tester can add records
 * and see the Dashboard. All the real work goes through the Organizer.
 *
 * This is the first user-testing version. Data stays in memory only and is
 * gone when the app closes. CSV saving comes later.
 */
public final class App {

    // ---------- Constants ----------
    // The window title and the menu choices, kept in one place.
    static final String APP_TITLE = "VR&E Student Veteran Organizer";
    static final int COMING_UP_DAYS = 7;
    private static final String[] MENU = {
        "Dashboard", "Overdue items", "Reminders (5 and 1 day)", "Coming up (7 days)",
        "Add task", "Add request", "Add payment",
        "Mark task done", "Record payment received",
        "Load demo data", "Quit"
    };

    // Private constructor: App only holds static methods, so no one creates one.
    private App() { }

    // =====================================================================
    // Main menu loop
    // =====================================================================

    public static void main(String[] args) {
        Organizer organizer = new Organizer();
        boolean running = true;

        // Keep showing the menu until the user picks Quit or closes the window.
        while (running) {
            Object pick = JOptionPane.showInputDialog(null, "What would you like to do?",
                    APP_TITLE, JOptionPane.QUESTION_MESSAGE, null, MENU, MENU[0]);
            if (pick == null || pick.equals("Quit")) {
                running = false;
                continue;
            }
            LocalDate today = LocalDate.now();

            // Send each menu choice to its own method.
            switch (pick.toString()) {
                case "Dashboard"                -> show(dashboardText(organizer, today));
                case "Overdue items"            -> show(overdueText(organizer, today));
                case "Reminders (5 and 1 day)"  -> show(remindersText(organizer, today));
                case "Coming up (7 days)"       -> show(comingUpText(organizer, today));
                case "Add task"                 -> addTask(organizer, today);
                case "Add request"              -> addRequest(organizer, today);
                case "Add payment"              -> addPayment(organizer, today);
                case "Mark task done"           -> markTaskDone(organizer, today);
                case "Record payment received"  -> recordPayment(organizer, today);
                case "Load demo data"           -> loadDemoData(organizer, today);
                default                         -> { }
            }
        }
    }

    // =====================================================================
    // Screens that show lists (these return plain text so tests can check them)
    // =====================================================================

    /** Every pending item, most urgent first, with OVERDUE marked. */
    static String dashboardText(Organizer organizer, LocalDate today) {
        List<TrackedItem> items = organizer.getDashboard();
        StringBuilder sb = new StringBuilder("DASHBOARD for " + today + "\n\n");
        if (items.isEmpty()) sb.append("Nothing pending. Add a task, request, or payment.\n");
        for (TrackedItem item : items) sb.append(line(item, today)).append("\n");

        // The quick numbers at the bottom.
        sb.append("\nOverdue: ").append(organizer.getOverdue(today).size());
        sb.append("   Reminders: ").append(organizer.getReminders(today).size());
        sb.append("   Coming up in ").append(COMING_UP_DAYS).append(" days: ")
          .append(organizer.getComingUp(today, COMING_UP_DAYS).size());
        sb.append("\nTotal still owed: $").append(organizer.getTotalOutstanding());
        return sb.toString();
    }

    /** Only the items whose next action date has passed, with how many days late. */
    static String overdueText(Organizer organizer, LocalDate today) {
        List<TrackedItem> items = organizer.getOverdue(today);
        StringBuilder sb = new StringBuilder("OVERDUE ITEMS (" + items.size() + ")\n\n");
        if (items.isEmpty()) sb.append("Nothing is overdue.\n");
        for (TrackedItem item : items) {
            long late = item.getNextActionDate().until(today, java.time.temporal.ChronoUnit.DAYS);
            sb.append(item.getId()).append("  ").append(late).append(" day(s) late  ")
              .append(item.getSummaryLine()).append("\n");
        }
        return sb.toString();
    }

    /** Items due within 5 days, each with its reminder label (5-day, 1-day, or today). */
    static String remindersText(Organizer organizer, LocalDate today) {
        List<TrackedItem> items = organizer.getReminders(today);
        StringBuilder sb = new StringBuilder("REMINDERS (" + items.size() + ")\n");
        sb.append("You get a ").append(Organizer.FIRST_REMINDER_DAYS).append("-day reminder and a ")
          .append(Organizer.SECOND_REMINDER_DAYS).append("-day reminder before each deadline.\n\n");
        if (items.isEmpty()) sb.append("No reminders right now.\n");
        for (TrackedItem item : items) sb.append(line(item, today)).append("\n");
        return sb.toString();
    }

    /** Pending items due from today through the next 7 days. */
    static String comingUpText(Organizer organizer, LocalDate today) {
        List<TrackedItem> items = organizer.getComingUp(today, COMING_UP_DAYS);
        StringBuilder sb = new StringBuilder("COMING UP IN " + COMING_UP_DAYS + " DAYS (" + items.size() + ")\n\n");
        if (items.isEmpty()) sb.append("Nothing due this week.\n");
        for (TrackedItem item : items) sb.append(line(item, today)).append("\n");
        return sb.toString();
    }

    /** One Dashboard line. A flag at the front shows overdue items and reminders. */
    static String line(TrackedItem item, LocalDate today) {
        String flag = flag(item, today);
        return String.format("%-15s", flag) + item.getId() + "  next: " + item.getNextActionDate()
                + "  " + item.getSummaryLine();
    }

    /**
     * Picks the flag for an item based on how many days are left.
     * Past due is OVERDUE. Due today is DUE TODAY. Within 1 day is the 1-day reminder.
     * Within 5 days is the 5-day reminder. Anything later gets no flag.
     */
    static String flag(TrackedItem item, LocalDate today) {
        if (item.getNextActionDate() == null) return "";
        if (item.isOverdue(today)) return "[OVERDUE]";
        long daysLeft = today.until(item.getNextActionDate(), java.time.temporal.ChronoUnit.DAYS);
        if (daysLeft == 0) return "[DUE TODAY]";
        if (daysLeft <= Organizer.SECOND_REMINDER_DAYS) return "[1-DAY]";
        if (daysLeft <= Organizer.FIRST_REMINDER_DAYS) return "[5-DAY]";
        return "";
    }

    // =====================================================================
    // Screens that add or change records
    // Each one asks for input, builds the record, and lets the Organizer check it.
    // =====================================================================

    private static void addTask(Organizer organizer, LocalDate today) {
        String title = ask("Task title:");
        if (title == null) return;
        LocalDate due = askDate("Due date (YYYY-MM-DD):", today.plusDays(Organizer.DEFAULT_CHECKIN_DAYS));
        if (due == null) return;
        save(() -> organizer.addTask(new Task(organizer.nextId(Organizer.TASK_PREFIX), title, today, due)),
             "Task added.");
    }

    private static void addRequest(Organizer organizer, LocalDate today) {
        String title = ask("What are you requesting? (for example, a laptop)");
        if (title == null) return;
        Object cat = JOptionPane.showInputDialog(null, "Category:", APP_TITLE,
                JOptionPane.QUESTION_MESSAGE, null, RequestCategory.values(), RequestCategory.EQUIPMENT);
        if (cat == null) return;
        LocalDate checkIn = askDate("When should you check in on it? (YYYY-MM-DD)",
                today.plusDays(Organizer.DEFAULT_CHECKIN_DAYS));
        if (checkIn == null) return;

        // A new request is marked submitted today, with one planned check-in.
        Request r = new Request(organizer.nextId(Organizer.REQUEST_PREFIX), title, today, (RequestCategory) cat);
        r.submit(today);
        r.addFollowUp(new FollowUp(today, "Counselor", "Request submitted", checkIn));
        save(() -> organizer.addRequest(r), "Request added.");
    }

    private static void addPayment(Organizer organizer, LocalDate today) {
        String title = ask("What is the payment for? (for example, textbook reimbursement)");
        if (title == null) return;
        BigDecimal amount = askMoney("Amount expected (for example, 184.50):");
        if (amount == null) return;
        LocalDate by = askDate("Expected by (YYYY-MM-DD):", today.plusDays(Organizer.DEFAULT_CHECKIN_DAYS));
        if (by == null) return;
        save(() -> organizer.addPayment(new Payment(organizer.nextId(Organizer.PAYMENT_PREFIX), title, today, amount, by)),
             "Payment added.");
    }

    private static void markTaskDone(Organizer organizer, LocalDate today) {
        String id = ask("Task ID to mark done (for example, T-0001):");
        if (id == null) return;
        organizer.findTask(id.trim()).ifPresentOrElse(
            t -> { t.markComplete(today); show("Marked done: " + t.getTitle()); },
            () -> show("No task with ID " + id + "."));
    }

    private static void recordPayment(Organizer organizer, LocalDate today) {
        String id = ask("Payment ID (for example, P-0001):");
        if (id == null) return;
        var found = organizer.findPayment(id.trim());
        if (found.isEmpty()) { show("No payment with ID " + id + "."); return; }
        BigDecimal amount = askMoney("Amount received:");
        if (amount == null) return;
        Payment p = found.get();

        // Don't let more money come in than was expected.
        if (amount.signum() <= 0 || amount.compareTo(p.getBalance()) > 0) {
            show("Amount must be more than 0 and no more than $" + p.getBalance() + ".");
            return;
        }
        p.recordReceived(amount, today);
        show("Recorded. Still owed: $" + p.getBalance());
    }

    // =====================================================================
    // Demo data (fictional), set relative to today so testers always see
    // something overdue, something coming up, and something later
    // =====================================================================

    /** The menu version: loads the demo data and shows a note. */
    private static void loadDemoData(Organizer organizer, LocalDate today) {
        save(() -> loadDemoDataQuietly(organizer, today), "Demo data loaded. Open the Dashboard to see it.");
    }

    /** Adds the demo records with no dialogs, so the tests can use it too. */
    static void loadDemoDataQuietly(Organizer organizer, LocalDate today) throws ValidationException {
        organizer.addTask(new Task(organizer.nextId(Organizer.TASK_PREFIX),
                "Turn in progress report", today.minusDays(20), today.minusDays(5)));
        organizer.addTask(new Task(organizer.nextId(Organizer.TASK_PREFIX),
                "Sign enrollment form", today.minusDays(3), today.plusDays(5)));

        Request r = new Request(organizer.nextId(Organizer.REQUEST_PREFIX),
                "Laptop for Java coursework", today.minusDays(30), RequestCategory.EQUIPMENT);
        r.submit(today.minusDays(28));
        r.addFollowUp(new FollowUp(today.minusDays(14), "Counselor", "Asked about status", today.plusDays(1)));
        organizer.addRequest(r);

        Payment p = new Payment(organizer.nextId(Organizer.PAYMENT_PREFIX),
                "Textbook reimbursement", today.minusDays(25), new BigDecimal("184.50"), today.minusDays(9));
        p.setRequestId(r.getId());
        p.recordReceived(new BigDecimal("50.00"), today.minusDays(15));
        organizer.addPayment(p);

        organizer.addTask(new Task(organizer.nextId(Organizer.TASK_PREFIX),
                "Meet with counselor", today, today.plusDays(Organizer.DEFAULT_CHECKIN_DAYS)));
    }

    // =====================================================================
    // Small helpers for dialogs and input checks
    // =====================================================================

    /** A save step that might fail validation. */
    @FunctionalInterface
    interface SaveStep { void run() throws ValidationException; }

    /** Runs a save and shows either the success note or every problem found. */
    private static void save(SaveStep step, String successNote) {
        try {
            step.run();
            show(successNote);
        } catch (ValidationException e) {
            show("Please fix:\n- " + String.join("\n- ", e.getProblems()));
        }
    }

    private static void show(String message) {
        JOptionPane.showMessageDialog(null, message, APP_TITLE, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Asks for text. Returns null if the user cancels. */
    private static String ask(String prompt) {
        return JOptionPane.showInputDialog(null, prompt, APP_TITLE, JOptionPane.QUESTION_MESSAGE);
    }

    /**
     * Asks for a date and keeps asking until it's valid or the user cancels.
     * The box starts filled in with a suggested date (30 days out), which the user can change.
     */
    private static LocalDate askDate(String prompt, LocalDate suggested) {
        while (true) {
            String text = JOptionPane.showInputDialog(null, prompt + "\n(Suggested: " + Organizer.DEFAULT_CHECKIN_DAYS
                    + " days from today)", suggested.toString());
            if (text == null) return null;
            LocalDate d = parseDate(text);
            if (d != null) return d;
            show("Please type the date like 2026-12-15.");
        }
    }

    /** Asks for a dollar amount and keeps asking until it's valid or the user cancels. */
    private static BigDecimal askMoney(String prompt) {
        while (true) {
            String text = ask(prompt);
            if (text == null) return null;
            BigDecimal m = parseMoney(text);
            if (m != null) return m;
            show("Please type a number like 184.50.");
        }
    }

    /** Turns "2026-12-15" into a date, or null if it doesn't fit that pattern. */
    static LocalDate parseDate(String text) {
        try { return LocalDate.parse(text.trim()); }
        catch (DateTimeParseException e) { return null; }
    }

    /** Turns "184.50" or "$184.50" into an amount, or null if it isn't a number. */
    static BigDecimal parseMoney(String text) {
        try { return new BigDecimal(text.trim().replace("$", "").replace(",", "")); }
        catch (NumberFormatException e) { return null; }
    }
}
