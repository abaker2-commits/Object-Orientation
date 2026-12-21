package vre.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import vre.model.EquipmentOption;
import vre.model.Exportable;
import vre.model.FollowUp;
import vre.model.Payment;
import vre.model.Request;
import vre.model.RequestCategory;
import vre.model.Task;
import vre.model.TrackedItem;
import vre.model.Vendor;

/**
 * PolymorphismDemo is a short console program that shows the two ideas from Module 10.
 *
 * Part 1 uses polymorphism through inheritance. One list of TrackedItem holds a task,
 * a request, and a payment. The same method calls give different answers for each one.
 *
 * Part 2 uses polymorphism through an interface. One list of Exportable holds those
 * same three items plus a vendor and a piece of equipment, which are not TrackedItems.
 *
 * Run it with: ant demo
 */
public final class PolymorphismDemo {

    // A fixed "today" so the output is the same every time it runs.
    static final LocalDate TODAY = LocalDate.of(2026, 12, 21);

    private PolymorphismDemo() { }

    public static void main(String[] args) {
        // ---------- Build some sample records ----------
        Task task = new Task("T1", "Upload progress report", TODAY.minusDays(10), TODAY.minusDays(2));

        Request request = new Request("R1", "Laptop for coursework", TODAY.minusDays(20), RequestCategory.EQUIPMENT);
        request.submit(TODAY.minusDays(14));
        request.addFollowUp(new FollowUp(TODAY.minusDays(7), "VR&E counselor", "Sent quote", TODAY.plusDays(3)));

        Payment payment = new Payment("P1", "Supply reimbursement", TODAY.minusDays(30),
                new BigDecimal("250.00"), TODAY.plusDays(10));
        payment.recordReceived(new BigDecimal("100.00"), TODAY.minusDays(5));

        Vendor vendor = new Vendor("V1", "Campus Bookstore", "bookstore.example.edu");
        vendor.confirm(TODAY.minusDays(12), "Confirmed by counselor email");

        EquipmentOption laptop = new EquipmentOption("E1", "Laptop, 16 GB", "Computer",
                new BigDecimal("899.99"), TODAY.minusDays(4));
        laptop.setVendorId("V1");

        // ---------- Part 1: polymorphism with an abstract class ----------
        // The list type is the parent class, but each item is really a subclass.
        List<TrackedItem> dashboard = new ArrayList<>();
        dashboard.add(task);
        dashboard.add(request);
        dashboard.add(payment);

        System.out.println("PART 1: One TrackedItem list, three kinds of items");
        System.out.println("Today is " + TODAY);
        for (TrackedItem item : dashboard) {
            // Java picks the right getSummaryLine() and getNextActionDate() at run time.
            System.out.println("  " + item.getSummaryLine());
            System.out.println("      next action: " + item.getNextActionDate()
                    + "   overdue: " + item.isOverdue(TODAY));
        }

        // ---------- Part 2: polymorphism with an interface ----------
        // Vendor and EquipmentOption are not TrackedItems, but they are all Exportable.
        List<Exportable> exportList = new ArrayList<>(dashboard);
        exportList.add(vendor);
        exportList.add(laptop);

        System.out.println();
        System.out.println("PART 2: One Exportable list, five kinds of records");
        for (String row : exportAll(exportList)) {
            System.out.println("  " + row);
        }
    }

    /**
     * Turns any Exportable records into CSV rows.
     * This method only knows about the interface, so a new record type
     * can be added later without changing anything here.
     */
    static List<String> exportAll(List<? extends Exportable> records) {
        List<String> rows = new ArrayList<>();
        for (Exportable record : records) {
            rows.add(record.toExportRow());
        }
        return rows;
    }
}
