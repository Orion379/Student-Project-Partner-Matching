package student.project.partner.matching.exceptions;

/**
 * Thrown when an operation needs an existing student by ID and none matches.
 * Checked deliberately: findById/updateStudent/deleteStudent callers must
 * handle "the student wasn't there" as a distinct, expected outcome rather
 * than treating it like a bug.
 */
public class StudentNotFoundException extends Exception {

    public StudentNotFoundException(String studentId) {
        super("No student found with ID " + studentId + ".");
    }
}
