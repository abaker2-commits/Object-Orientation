import static org.junit.jupiter.api.Assertions.*;

import java.time.ZonedDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** JUnit 5 tests that check the code matches the UML design. */
class AssignmentTest {

    private ZonedDateTime dueEastern;
    private Assignment a;
    private Course course;

    // ---------- Fresh objects before every test ----------
    @BeforeEach
    void setUp() {
        dueEastern = ZonedDateTime.of(2026, 11, 22, 23, 59, 0, 0, Assignment.COURSE_ZONE);
        a = new Assignment("Lab", 6, 25, dueEastern);
        course = new Course("CS 3700", "Object Orientation", "Dr. Femi Ojo");
    }

    // ---------- Time zones ----------

    @Test
    void pacificTimeIsThreeHoursEarlier() {
        ZonedDateTime pt = a.getDuePacific();
        assertEquals(20, pt.getHour());
        assertEquals(59, pt.getMinute());
        assertEquals(22, pt.getDayOfMonth());
    }

    @Test
    void conversionWorksDuringDaylightTime() {
        // In July both zones are on daylight time. The gap is still 3 hours.
        Assignment summer = new Assignment("Summer lab", 1, 10,
            ZonedDateTime.of(2026, 7, 10, 23, 59, 0, 0, Assignment.COURSE_ZONE));
        assertEquals(20, summer.getDuePacific().getHour());
    }

    @Test
    void overdueOnlyWhenLateAndNotTurnedIn() {
        ZonedDateTime after = dueEastern.plusMinutes(1);
        assertTrue(a.isOverdue(after));
        a.submit();
        assertFalse(a.isOverdue(after));
    }

    // ---------- Status rules ----------

    @Test
    void newAssignmentStartsNotStarted() {
        assertEquals(AssignmentStatus.NOT_STARTED, a.getStatus());
        assertNull(a.getPointsEarned());
        assertEquals(-1, a.getPercent());
    }

    @Test
    void gradeRequiresSubmissionFirst() {
        assertThrows(IllegalStateException.class, () -> a.recordGrade(20));
    }

    @Test
    void gradeMustBeInRange() {
        a.submit();
        assertThrows(IllegalArgumentException.class, () -> a.recordGrade(26));
        assertThrows(IllegalArgumentException.class, () -> a.recordGrade(-1));
    }

    @Test
    void gradingSetsPercent() {
        a.submit();
        a.recordGrade(20);
        assertEquals(AssignmentStatus.GRADED, a.getStatus());
        assertEquals(80.0, a.getPercent(), 1e-9);
    }

    @Test
    void constructorRefusesBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new Assignment(" ", 6, 25, dueEastern));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("Lab", 0, 25, dueEastern));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("Lab", 6, -5, dueEastern));
        assertThrows(IllegalArgumentException.class, () -> new Assignment("Lab", 6, 25, null));
    }

    // ---------- Course ----------

    @Test
    void courseAddsAndTotalsPoints() {
        course.addAssignment("A", 6, 25, dueEastern);
        course.addAssignment("B", 6, 45, dueEastern);
        assertEquals(2, course.getAssignments().size());
        assertEquals(70, course.getTotalPointsPossible());
    }

    @Test
    void upcomingIsSortedAndSkipsSubmitted() {
        Assignment later = course.addAssignment("Later", 6, 10, dueEastern.plusDays(2));
        Assignment sooner = course.addAssignment("Sooner", 6, 10, dueEastern);
        Assignment done = course.addAssignment("Done", 6, 10, dueEastern.plusDays(1));
        done.submit();
        ZonedDateTime now = dueEastern.minusDays(1);
        assertEquals(sooner, course.getUpcoming(now).get(0));
        assertEquals(later, course.getUpcoming(now).get(1));
        assertEquals(2, course.getUpcoming(now).size());
    }

    @Test
    void currentPercentCountsOnlyGradedWork() {
        assertEquals(-1, course.getCurrentPercent());
        Assignment graded = course.addAssignment("Graded", 6, 50, dueEastern);
        course.addAssignment("Not graded", 6, 50, dueEastern);
        graded.submit();
        graded.recordGrade(45);
        assertEquals(90.0, course.getCurrentPercent(), 1e-9);
    }

    @Test
    void assignmentListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class,
            () -> course.getAssignments().add(a));
    }
}
