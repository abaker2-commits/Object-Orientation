package vre.model;

import java.time.LocalDate;

/**
 * A Task is something the student needs to do or turn in, such as a progress report
 * for a VR&E counselor or a signed form. It extends TrackedItem (inheritance).
 */
public class Task extends TrackedItem {

    // ---------- Task fields ----------
    private LocalDate dueDate;
    private LocalDate completedOn;
    private TaskStatus status;

    // ---------- Constructor ----------
    // New tasks always start as TO_DO.
    public Task(String id, String title, LocalDate createdOn, LocalDate dueDate) {
        super(id, title, createdOn);
        this.dueDate = dueDate;
        this.status = TaskStatus.TO_DO;
    }

    // ---------- Behavior ----------

    /** Marks the task done and records the date. */
    public void markComplete(LocalDate date) {
        this.status = TaskStatus.DONE;
        this.completedOn = date;
    }

    /** A task's next action is its due date, until it is done. */
    @Override
    public LocalDate getNextActionDate() {
        return status == TaskStatus.DONE ? null : dueDate;
    }

    @Override
    public String getSummaryLine() {
        return "Task: " + getTitle() + " (due " + dueDate + ", " + status + ")";
    }

    // ---------- Exportable ----------
    // A task exports its due date, status, and completed date.
    @Override
    public String getExportLabel() { return "Task"; }

    @Override
    public String toCsvLine() {
        return Exportable.csv(getId(), getTitle(), dueDate, status, completedOn);
    }

    // ---------- Getters and setters ----------
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getCompletedOn() { return completedOn; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}
