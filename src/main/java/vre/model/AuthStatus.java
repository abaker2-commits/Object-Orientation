package vre.model;

/**
 * The user's own note on whether a vendor has been confirmed for a request.
 * This is a record of what the user was told, not a promise of coverage.
 */
public enum AuthStatus {
    NOT_VERIFIED, AWAITING_CONFIRMATION, CONFIRMED_FOR_REQUEST
}
