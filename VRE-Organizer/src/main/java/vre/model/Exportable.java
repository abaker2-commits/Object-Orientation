package vre.model;

/**
 * Exportable is a contract for anything the organizer can save as one CSV line.
 * It says what a class must do (give a label and a CSV line), not how to do it.
 *
 * Tasks, requests, and payments use it through TrackedItem. Vendor and
 * EquipmentOption use it too, even though they are not TrackedItems.
 * That means the export code can treat all five the same way.
 */
public interface Exportable {

    // ---------- Methods every class must write ----------

    /** A short label for the kind of record, like "Task" or "Vendor". */
    String getExportLabel();

    /** All the record's fields as one CSV line, in the order the class chooses. */
    String toCsvLine();

    // ---------- Shared behavior ----------

    /**
     * A default method, so every class gets it for free.
     * It puts the label in front of the CSV line, which makes a mixed list easy to read.
     */
    default String toExportRow() {
        return getExportLabel() + "," + toCsvLine();
    }

    /**
     * A helper any class can use to build a CSV line.
     * Empty values become blank, and values with commas or quotes get wrapped in quotes.
     */
    static String csv(Object... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) line.append(',');
            String v = values[i] == null ? "" : values[i].toString();
            if (v.contains(",") || v.contains("\"")) {
                v = "\"" + v.replace("\"", "\"\"") + "\"";
            }
            line.append(v);
        }
        return line.toString();
    }
}
