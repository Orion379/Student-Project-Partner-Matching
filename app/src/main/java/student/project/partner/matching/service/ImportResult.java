package student.project.partner.matching.service;

import java.util.List;
import student.project.partner.matching.model.Student;

/** Result of a bulk import/load: the students that parsed OK, plus how many rows didn't. */
public class ImportResult {

    private final List<Student> students;
    private final int skippedCount;

    public ImportResult(List<Student> students, int skippedCount) {
        this.students = students;
        this.skippedCount = skippedCount;
    }

    public List<Student> getStudents() {
        return students;
    }

    public int getSkippedCount() {
        return skippedCount;
    }
}
