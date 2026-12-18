package vre.app;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import vre.service.Organizer;

/** Checks the App's text screens and input helpers without opening any windows. */
class AppTest {

    private final LocalDate today = LocalDate.of(2026, 12, 10);

    // ---------- Demo data shows overdue and coming-up items ----------
    @Test
    void demoDataShowsOverdueItemsOnDashboard() throws Exception {
        Organizer o = new Organizer();
        App.loadDemoDataQuietly(o, today);
        String text = App.dashboardText(o, today);
        assertTrue(text.matches("(?s).*\\[OVERDUE\\]\\s+T-0001.*"));
        assertTrue(text.matches("(?s).*\\[OVERDUE\\]\\s+P-0001.*"));
        assertTrue(text.contains("Overdue: 2"));
        assertTrue(text.contains("Total still owed: $134.50"));
    }

    @Test
    void overdueScreenShowsDaysLate() throws Exception {
        Organizer o = new Organizer();
        App.loadDemoDataQuietly(o, today);
        String text = App.overdueText(o, today);
        assertTrue(text.contains("OVERDUE ITEMS (2)"));
        assertTrue(text.contains("5 day(s) late"));
        assertTrue(text.contains("9 day(s) late"));
    }

    @Test
    void emptyOrganizerSaysNothingPending() {
        Organizer o = new Organizer();
        assertTrue(App.dashboardText(o, today).contains("Nothing pending"));
        assertTrue(App.overdueText(o, today).contains("Nothing is overdue"));
    }

    // ---------- Reminders ----------
    @Test
    void demoDataShowsFiveDayAndOneDayReminders() throws Exception {
        Organizer o = new Organizer();
        App.loadDemoDataQuietly(o, today);
        String text = App.remindersText(o, today);
        assertTrue(text.contains("REMINDERS (2)"));
        assertTrue(text.contains("[1-DAY]") && text.contains("R-0001"));
        assertTrue(text.contains("[5-DAY]") && text.contains("T-0002"));
    }

    @Test
    void flagMatchesDaysLeft() throws Exception {
        assertEquals("[OVERDUE]", App.flag(task(-1), today));
        assertEquals("[DUE TODAY]", App.flag(task(0), today));
        assertEquals("[1-DAY]", App.flag(task(1), today));
        assertEquals("[5-DAY]", App.flag(task(2), today));
        assertEquals("[5-DAY]", App.flag(task(5), today));
        assertEquals("", App.flag(task(6), today));
        assertEquals("", App.flag(task(30), today));
    }

    /** A task due the given number of days from today (negative means past due). */
    private vre.model.Task task(int daysFromToday) {
        return new vre.model.Task("T-9999", "Test", today.minusDays(40), today.plusDays(daysFromToday));
    }

    // ---------- Input helpers ----------
    @Test
    void parseDateAcceptsGoodDatesOnly() {
        assertEquals(LocalDate.of(2026, 12, 15), App.parseDate(" 2026-12-15 "));
        assertNull(App.parseDate("12/15/2026"));
    }

    @Test
    void parseMoneyHandlesDollarSignsAndCommas() {
        assertEquals(new BigDecimal("1184.50"), App.parseMoney("$1,184.50"));
        assertNull(App.parseMoney("abc"));
    }
}
