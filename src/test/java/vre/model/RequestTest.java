package vre.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests for Request: status changes, follow-ups, and next action dates. */
class RequestTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    private Request newLaptopRequest() {
        return new Request("R1", "Laptop for coursework", TODAY.minusDays(30), RequestCategory.EQUIPMENT);
    }

    @Test
    void newRequestStartsAsDraft() {
        assertEquals(RequestStatus.DRAFT, newLaptopRequest().getStatus());
    }

    @Test
    void submitSetsDateAndStatus() {
        Request r = newLaptopRequest();
        r.submit(TODAY.minusDays(20));
        assertEquals(RequestStatus.SUBMITTED, r.getStatus());
        assertEquals(TODAY.minusDays(20), r.getSubmittedOn());
    }

    @Test
    void nextActionIsLatestPlannedCheckIn() {
        Request r = newLaptopRequest();
        r.submit(TODAY.minusDays(20));
        r.addFollowUp(new FollowUp(TODAY.minusDays(14), "Counselor", "Sent quote", TODAY.minusDays(7)));
        r.addFollowUp(new FollowUp(TODAY.minusDays(7), "Counselor", "Still in review", TODAY.plusDays(7)));
        assertEquals(TODAY.plusDays(7), r.getNextActionDate());
        assertFalse(r.isOverdue(TODAY));
    }

    @Test
    void missedCheckInMakesRequestOverdue() {
        Request r = newLaptopRequest();
        r.submit(TODAY.minusDays(20));
        r.addFollowUp(new FollowUp(TODAY.minusDays(14), "Counselor", "Sent quote", TODAY.minusDays(2)));
        assertTrue(r.isOverdue(TODAY));
    }

    @Test
    void closedRequestHasNothingPending() {
        Request r = newLaptopRequest();
        r.addFollowUp(new FollowUp(TODAY.minusDays(14), "Counselor", "Sent quote", TODAY.minusDays(2)));
        r.updateStatus(RequestStatus.FULFILLED, TODAY);
        assertNull(r.getNextActionDate());
        assertFalse(r.isOverdue(TODAY));
    }

    @Test
    void followUpListCannotBeChangedFromOutside() {
        Request r = newLaptopRequest();
        assertThrows(UnsupportedOperationException.class,
            () -> r.getFollowUps().add(new FollowUp(TODAY, "x", "y", null)));
    }
}
