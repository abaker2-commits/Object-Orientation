package vre.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests for Vendor confirmation and EquipmentOption price freshness. */
class EquipmentAndVendorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    @Test
    void vendorStartsUnverifiedThenConfirms() {
        Vendor v = new Vendor("V1", "Sample Computer Store", "https://example.com");
        assertEquals(AuthStatus.NOT_VERIFIED, v.getAuthStatus());
        v.confirm(TODAY, "Confirmed by counselor email");
        assertEquals(AuthStatus.CONFIRMED_FOR_REQUEST, v.getAuthStatus());
        assertEquals(TODAY, v.getConfirmedOn());
    }

    @Test
    void priceOlderThanLimitIsStale() {
        EquipmentOption e = new EquipmentOption("E1", "Laptop", "Computer",
                new BigDecimal("899.99"), TODAY.minusDays(45));
        assertTrue(e.isPriceStale(TODAY, 30));
        assertFalse(e.isPriceStale(TODAY, 60));
    }
}
