import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Module 6 Assignment 2: Designing Classes with UML
 * Author: Andrea Baker
 *
 * An Assignment is one piece of graded coursework, such as a discussion post or a lab.
 *
 * Why this class: my courses post deadlines in Eastern time, and I live in Pacific time.
 * This class stores the official Eastern due time and converts it for me, so I never
 * have to do the math in my head. ZoneId handles daylight saving time automatically.
 */
public class Assignment {

    // ---------- Constants ----------
    // Shared by every Assignment, so they are static. Final means they never change.
    public static final ZoneId COURSE_ZONE = ZoneId.of("America/New_York");
    public static final ZoneId MY_ZONE = ZoneId.of("America/Los_Angeles");

    // ---------- Attributes ----------
    // All private, so other classes must use the methods below (encapsulation).
    private final String title;
    private final int module;
    private final int pointsPossible;
    private final ZonedDateTime dueEastern;
    private AssignmentStatus status;
    private Integer pointsEarned;            // Integer, not int, so it can be null before grading

    // ---------- Constructor ----------
    // Checks the inputs first, so an Assignment can never be created in a broken state.
    public Assignment(String title, int module, int pointsPossible, ZonedDateTime dueEastern) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (module < 1) {
            throw new IllegalArgumentException("Module number must be 1 or more.");
        }
        if (pointsPossible < 0) {
            throw new IllegalArgumentException("Points possible can't be negative.");
        }
        if (dueEastern == null) {
            throw new IllegalArgumentException("Due date is required.");
        }
        this.title = title.trim();
        this.module = module;
        this.pointsPossible = pointsPossible;
        this.dueEastern = dueEastern.withZoneSameInstant(COURSE_ZONE);   // always store in course time
        this.status = AssignmentStatus.NOT_STARTED;
        this.pointsEarned = null;
    }

    // ---------- Time zone behavior ----------

    /** The same due moment shown in Pacific time. */
    public ZonedDateTime getDuePacific() {
        return dueEastern.withZoneSameInstant(MY_ZONE);
    }

    /** Hours left until the deadline. Negative once it has passed. */
    public long hoursUntilDue(ZonedDateTime now) {
        return Duration.between(now, dueEastern).toHours();
    }

    /** Overdue means the deadline passed and it still wasn't turned in. */
    public boolean isOverdue(ZonedDateTime now) {
        boolean turnedIn = status == AssignmentStatus.SUBMITTED || status == AssignmentStatus.GRADED;
        return !turnedIn && now.isAfter(dueEastern);
    }

    // ---------- Status changes ----------

    /** Marks the assignment as being worked on. Can't go backward after it is turned in. */
    public void start() {
        if (status != AssignmentStatus.NOT_STARTED) {
            throw new IllegalStateException("Only a not-started assignment can be started.");
        }
        status = AssignmentStatus.IN_PROGRESS;
    }

    /** Marks the assignment as turned in. */
    public void submit() {
        if (status == AssignmentStatus.GRADED) {
            throw new IllegalStateException("This assignment is already graded.");
        }
        status = AssignmentStatus.SUBMITTED;
    }

    /** Records the grade. The score must be between 0 and the points possible. */
    public void recordGrade(int points) {
        if (status != AssignmentStatus.SUBMITTED) {
            throw new IllegalStateException("Submit the assignment before recording a grade.");
        }
        if (points < 0 || points > pointsPossible) {
            throw new IllegalArgumentException("Score must be from 0 to " + pointsPossible + ".");
        }
        pointsEarned = points;
        status = AssignmentStatus.GRADED;
    }

    /** The grade as a percent, or -1 if it hasn't been graded yet. */
    public double getPercent() {
        if (pointsEarned == null || pointsPossible == 0) return -1;
        return 100.0 * pointsEarned / pointsPossible;
    }

    // ---------- Getters (no setters for fixed facts like title and due date) ----------
    public String getTitle() { return title; }
    public int getModule() { return module; }
    public int getPointsPossible() { return pointsPossible; }
    public ZonedDateTime getDueEastern() { return dueEastern; }
    public AssignmentStatus getStatus() { return status; }
    public Integer getPointsEarned() { return pointsEarned; }

    @Override
    public String toString() {
        return "Module " + module + ": " + title + " (" + pointsPossible + " pts, " + status + ")";
    }
}
