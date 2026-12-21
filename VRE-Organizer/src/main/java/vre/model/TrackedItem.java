package vre.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * TrackedItem is the parent of every record that has a date needing attention:
 * tasks, requests, and payments. It is abstract, so it can't be created on its own.
 *
 * Each subclass decides what its "next action date" means. The Dashboard can then ask
 * any item for that date without knowing which kind of item it is (polymorphism).
 *
 * It also implements Exportable. TrackedItem stays abstract, so it does not have to
 * write toCsvLine() itself. Each subclass writes its own version.
 */
public abstract class TrackedItem implements Exportable {

    // ---------- Shared fields ----------
    // Private, so other classes must go through the getters and setters (encapsulation).
    private final String id;
    private String title;
    private final LocalDate createdOn;
    private String notes;

    // ---------- Constructor ----------
    // Every item needs an ID, a title, and the date it was created. Notes start empty.
    protected TrackedItem(String id, String title, LocalDate createdOn) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = title;
        this.createdOn = Objects.requireNonNull(createdOn, "createdOn");
        this.notes = "";
    }

    // ---------- Methods each subclass must write ----------

    /** The date this item next needs attention, or null if nothing is pending. */
    public abstract LocalDate getNextActionDate();

    /** A one-line description for lists and the Dashboard. */
    public abstract String getSummaryLine();

    // ---------- Shared behavior ----------

    /**
     * True when the next action date has passed. Items with nothing pending are never overdue.
     * It is final so every subclass uses the same overdue rule. Each one only supplies its own date.
     */
    public final boolean isOverdue(LocalDate today) {
        LocalDate next = getNextActionDate();
        return next != null && next.isBefore(today);
    }

    // ---------- Getters and setters ----------
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getCreatedOn() { return createdOn; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }

    @Override
    public String toString() { return getSummaryLine(); }
}
