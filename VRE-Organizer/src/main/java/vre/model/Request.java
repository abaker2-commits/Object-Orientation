package vre.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Request is something the student asked for, such as a laptop or tutoring.
 * It keeps its own list of follow-ups and extends TrackedItem (inheritance).
 */
public class Request extends TrackedItem {

    // ---------- Request fields ----------
    private RequestCategory category;
    private LocalDate submittedOn;
    private RequestStatus status;
    private LocalDate statusChangedOn;
    private final List<FollowUp> followUps = new ArrayList<>();

    // ---------- Constructor ----------
    // New requests start as DRAFT until the user marks them submitted.
    public Request(String id, String title, LocalDate createdOn, RequestCategory category) {
        super(id, title, createdOn);
        this.category = category;
        this.status = RequestStatus.DRAFT;
        this.statusChangedOn = createdOn;
    }

    // ---------- Behavior ----------

    /** Marks the request submitted on a given date. */
    public void submit(LocalDate date) {
        this.submittedOn = date;
        updateStatus(RequestStatus.SUBMITTED, date);
    }

    /** Changes the status and remembers when it changed. */
    public void updateStatus(RequestStatus newStatus, LocalDate date) {
        this.status = newStatus;
        this.statusChangedOn = date;
    }

    /** Adds a logged contact to this request. */
    public void addFollowUp(FollowUp followUp) {
        followUps.add(followUp);
    }

    /**
     * The next action is the latest planned check-in from the follow-ups.
     * Closed requests and requests with no planned check-in have nothing pending.
     */
    @Override
    public LocalDate getNextActionDate() {
        if (status.isClosed()) return null;
        LocalDate latest = null;
        for (FollowUp f : followUps) {
            LocalDate d = f.getNextCheckIn();
            if (d != null && (latest == null || d.isAfter(latest))) latest = d;
        }
        return latest;
    }

    @Override
    public String getSummaryLine() {
        return "Request: " + getTitle() + " (" + category + ", " + status + ")";
    }

    // ---------- Exportable ----------
    // A request exports its category, status, and next check-in date.
    @Override
    public String getExportLabel() { return "Request"; }

    @Override
    public String toCsvLine() {
        return Exportable.csv(getId(), getTitle(), category, status, getNextActionDate());
    }

    // ---------- Getters and setters ----------
    public RequestCategory getCategory() { return category; }
    public void setCategory(RequestCategory category) { this.category = category; }
    public LocalDate getSubmittedOn() { return submittedOn; }
    public RequestStatus getStatus() { return status; }
    public LocalDate getStatusChangedOn() { return statusChangedOn; }

    /** Returns a read-only view, so follow-ups can only be added through addFollowUp. */
    public List<FollowUp> getFollowUps() { return Collections.unmodifiableList(followUps); }
}
