import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A Course holds its list of assignments.
 *
 * This is composition. The course creates and owns its assignments.
 * Outside code can read the list but can only add to it through addAssignment().
 */
public class Course {

    // ---------- Attributes ----------
    private final String code;
    private final String title;
    private final String instructor;
    private final List<Assignment> assignments = new ArrayList<>();

    // ---------- Constructor ----------
    public Course(String code, String title, String instructor) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code is required.");
        }
        this.code = code.trim();
        this.title = title;
        this.instructor = instructor;
    }

    // ---------- Managing assignments ----------

    /** Creates an assignment, adds it to this course, and returns it. */
    public Assignment addAssignment(String title, int module, int points, ZonedDateTime dueEastern) {
        Assignment a = new Assignment(title, module, points, dueEastern);
        assignments.add(a);
        return a;
    }

    /** A read-only view of all assignments. */
    public List<Assignment> getAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    /** Assignments not yet turned in, soonest deadline first. */
    public List<Assignment> getUpcoming(ZonedDateTime now) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment a : assignments) {
            boolean open = a.getStatus() == AssignmentStatus.NOT_STARTED
                        || a.getStatus() == AssignmentStatus.IN_PROGRESS;
            if (open && !now.isAfter(a.getDueEastern())) result.add(a);
        }
        result.sort(Comparator.comparing(Assignment::getDueEastern));
        return result;
    }

    /** Assignments whose deadline passed without being turned in. */
    public List<Assignment> getOverdue(ZonedDateTime now) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment a : assignments) {
            if (a.isOverdue(now)) result.add(a);
        }
        return result;
    }

    // ---------- Grade math ----------

    /** Total points of every assignment in the course. */
    public int getTotalPointsPossible() {
        int total = 0;
        for (Assignment a : assignments) total += a.getPointsPossible();
        return total;
    }

    /**
     * Current grade, counting only graded work.
     * Returns -1 when nothing has been graded yet.
     */
    public double getCurrentPercent() {
        int earned = 0;
        int possible = 0;
        for (Assignment a : assignments) {
            if (a.getStatus() == AssignmentStatus.GRADED) {
                earned += a.getPointsEarned();
                possible += a.getPointsPossible();
            }
        }
        return possible == 0 ? -1 : 100.0 * earned / possible;
    }

    // ---------- Getters ----------
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getInstructor() { return instructor; }

    @Override
    public String toString() {
        return code + " " + title + " with " + instructor;
    }
}
