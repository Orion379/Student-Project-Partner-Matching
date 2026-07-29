package student.project.partner.matching.exceptions;

/**
 * Thrown when trying to register a student whose ID already exists.
 * Checked (extends Exception, not RuntimeException) because callers -
 * particularly the UI - must decide what to show the user; it should not
 * be possible to accidentally let this propagate unhandled.
 */
public class DuplicateStudentException extends Exception {

    public DuplicateStudentException(String studentId) {
        super("A student with ID " + studentId + " already exists.");
    }
}
