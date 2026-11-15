package vre.model;

/**
 * The steps a request moves through. These are the user's own labels for tracking,
 * not official VA statuses.
 */
public enum RequestStatus {
    DRAFT, SUBMITTED, AWAITING_RESPONSE, APPROVED, DENIED, FULFILLED;

    /** A request is closed once it is denied or fulfilled. Nothing more to follow up on. */
    public boolean isClosed() {
        return this == DENIED || this == FULFILLED;
    }
}
