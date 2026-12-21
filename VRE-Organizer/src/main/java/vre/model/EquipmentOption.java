package vre.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * An EquipmentOption is an item the student is looking at, such as a laptop,
 * with an estimated price, the date that price was checked, and an optional vendor.
 */
public class EquipmentOption implements Exportable {

    // ---------- Fields ----------
    private final String id;
    private String name;
    private String category;
    private BigDecimal estimatedPrice;
    private LocalDate priceCheckedOn;
    private String vendorId;           // links to a Vendor by ID, or null

    // ---------- Constructor ----------
    public EquipmentOption(String id, String name, String category, BigDecimal estimatedPrice, LocalDate priceCheckedOn) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.estimatedPrice = estimatedPrice;
        this.priceCheckedOn = priceCheckedOn;
    }

    // ---------- Behavior ----------

    /** True when the price was checked more than the given number of days ago. */
    public boolean isPriceStale(LocalDate today, int maxDays) {
        return priceCheckedOn == null || priceCheckedOn.plusDays(maxDays).isBefore(today);
    }

    // ---------- Exportable ----------
    // Equipment exports its price and the date the price was checked.
    @Override
    public String getExportLabel() { return "Equipment"; }

    @Override
    public String toCsvLine() {
        return Exportable.csv(id, name, category, estimatedPrice, priceCheckedOn, vendorId);
    }

    // ---------- Getters and setters ----------
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(BigDecimal estimatedPrice) { this.estimatedPrice = estimatedPrice; }
    public LocalDate getPriceCheckedOn() { return priceCheckedOn; }
    public void setPriceCheckedOn(LocalDate priceCheckedOn) { this.priceCheckedOn = priceCheckedOn; }
    public String getVendorId() { return vendorId; }
    public void setVendorId(String vendorId) { this.vendorId = vendorId; }

    @Override
    public String toString() { return name + " ($" + estimatedPrice + ")"; }
}
