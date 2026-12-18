package vre.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests for Task: due dates, completion, and overdue logic. */
class TaskTest {

    // A fixed "today" keeps the tests from depending on the real date.
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    @Test
    void newTaskStartsAsToDo() {
        Task t = new Task("T1", "Progress report", TODAY, TODAY.plusDays(7));
        assertEquals(TaskStatus.TO_DO, t.getStatus());
    }

    @Test
    void openTaskPastDueIsOverdue() {
        Task t = new Task("T1", "Progress report", TODAY.minusDays(10), TODAY.minusDays(1));
        assertTrue(t.isOverdue(TODAY));
    }

    @Test
    void taskDueTodayIsNotOverdue() {
        Task t = new Task("T1", "Progress report", TODAY.minusDays(3), TODAY);
        assertFalse(t.isOverdue(TODAY));
    }

    @Test
    void completedTaskIsNeverOverdue() {
        Task t = new Task("T1", "Progress report", TODAY.minusDays(10), TODAY.minusDays(1));
        t.markComplete(TODAY);
        assertFalse(t.isOverdue(TODAY));
        assertNull(t.getNextActionDate());
        assertEquals(TODAY, t.getCompletedOn());
    }
}
