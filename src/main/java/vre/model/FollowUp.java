package vre.model;

import java.time.LocalDate;

/**
 * One contact about a request: when it happened, who it was with, what was said,
 * and when to check in next. A FollowUp only exists inside a Request (composition).
 */
public class FollowUp {

    // ---------- Fields ----------
    // Final, because a logged contact should not change after the fact.
    private final LocalDate date;
    private final String contact;
    private final String note;
    private final LocalDate nextCheckIn;

    // ---------- Constructor ----------
    public FollowUp(LocalDate date, String contact, String note, LocalDate nextCheckIn) {
        this.date = date;
        this.contact = contact;
        this.note = note;
        this.nextCheckIn = nextCheckIn;
    }

    // ---------- Getters ----------
    public LocalDate getDate() { return date; }
    public String getContact() { return contact; }
    public String getNote() { return note; }
    public LocalDate getNextCheckIn() { return nextCheckIn; }
}
