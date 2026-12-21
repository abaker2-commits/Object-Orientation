package vre.model;

import java.time.LocalDate;

/**
 * A Vendor is a store or company the student is considering, with a note on
 * whether it has been confirmed for a request. The user maintains this list.
 */
public class Vendor implements Exportable {

    // ---------- Fields ----------
    private final String id;
    private String name;
    private String website;
    private AuthStatus authStatus;
    private LocalDate confirmedOn;
    private String reference;          // for example, who confirmed it and how

    // ---------- Constructor ----------
    // New vendors start as NOT_VERIFIED.
    public Vendor(String id, String name, String website) {
        this.id = id;
        this.name = name;
        this.website = website;
        this.authStatus = AuthStatus.NOT_VERIFIED;
    }

    // ---------- Behavior ----------

    /** Records that the vendor was confirmed for a request, with the date and a reference note. */
    public void confirm(LocalDate date, String reference) {
        this.authStatus = AuthStatus.CONFIRMED_FOR_REQUEST;
        this.confirmedOn = date;
        this.reference = reference;
    }

    // ---------- Exportable ----------
    // A vendor is not a TrackedItem, but it can still be exported through the interface.
    @Override
    public String getExportLabel() { return "Vendor"; }

    @Override
    public String toCsvLine() {
        return Exportable.csv(id, name, website, authStatus, confirmedOn);
    }

    // ---------- Getters and setters ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public AuthStatus getAuthStatus() { return authStatus; }
    public void setAuthStatus(AuthStatus authStatus) { this.authStatus = authStatus; }
    public LocalDate getConfirmedOn() { return confirmedOn; }
    public String getReference() { return reference; }

    @Override
    public String toString() { return name + " (" + authStatus + ")"; }
}
