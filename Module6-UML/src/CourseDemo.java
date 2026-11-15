import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * CourseDemo runs the Course and Assignment classes with my real Module 6 schedule.
 * It prints each due time in Eastern (course time) and Pacific (my time).
 */
public class CourseDemo {

    // Format like "Sun Nov 22, 11:59 PM EST"
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("EEE MMM d, h:mm a z");

    public static void main(String[] args) {
        // ---------- Build the course ----------
        Course cs3700 = new Course("CS 3700 EOL 31", "Object Orientation", "Dr. Femi Ojo");

        // Helper to make 11:59 PM Eastern on a given November 2026 day.
        Assignment discussion = cs3700.addAssignment("Discussion: Testing Types", 6, 25, due(19));
        Assignment junit      = cs3700.addAssignment("Assignment 1: JUnit Testing", 6, 25, due(22));
        Assignment uml        = cs3700.addAssignment("Assignment 2: Designing Classes with UML", 6, 25, due(22));
        Assignment report     = cs3700.addAssignment("Assignment 3: Project Report 1", 6, 45, due(22));

        // ---------- Print the schedule ----------
        System.out.println(cs3700);
        System.out.println("Total points this module: " + cs3700.getTotalPointsPossible());
        System.out.println();
        for (Assignment a : cs3700.getAssignments()) {
            System.out.println(a.getTitle());
            System.out.println("   Due (course time): " + a.getDueEastern().format(FMT));
            System.out.println("   Due (my time):     " + a.getDuePacific().format(FMT));
        }

        // ---------- Show status changes and grading ----------
        // Pretend it is Friday, Nov 20, at noon Pacific.
        ZonedDateTime now = ZonedDateTime.of(2026, 11, 20, 12, 0, 0, 0, Assignment.MY_ZONE);
        discussion.submit();
        junit.start();

        System.out.println();
        System.out.println("Still open as of " + now.format(FMT) + ":");
        for (Assignment a : cs3700.getUpcoming(now)) {
            System.out.println("   " + a + ", " + a.hoursUntilDue(now) + " hours left");
        }

        // Example grade so the percent math shows. This is not a real grade.
        discussion.recordGrade(23);
        System.out.printf("%nSample grade on the discussion: %.1f%%%n", discussion.getPercent());
        System.out.printf("Current course percent (graded work only): %.1f%%%n", cs3700.getCurrentPercent());
    }

    /** 11:59 PM Eastern on the given day in November 2026. */
    private static ZonedDateTime due(int day) {
        return ZonedDateTime.of(2026, 11, day, 23, 59, 0, 0, Assignment.COURSE_ZONE);
    }
}
