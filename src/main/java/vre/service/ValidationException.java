package vre.service;

import java.util.List;

/**
 * Thrown when a record fails validation. It carries every problem found,
 * so the screen can show the user all of them at once instead of one at a time.
 */
public class ValidationException extends Exception {

    // ---------- Fields ----------
    // Version number for Java serialization. Exceptions are serializable by default.
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("serial")
    private final List<String> problems;

    // ---------- Constructor ----------
    public ValidationException(List<String> problems) {
        super(String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    // ---------- Getter ----------
    public List<String> getProblems() { return problems; }
}
