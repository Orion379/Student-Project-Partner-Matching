package student.project.partner.matching.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import student.project.partner.matching.model.Student;

/** Owns the in-memory list of students and all CRUD + search operations. */
public class StudentManager {

    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        if (findById(student.getId()).isPresent()) {
            throw new IllegalArgumentException("A student with ID " + student.getId() + " already exists.");
        }
        students.add(student);
    }

    public List<Student> getAllStudents() {
        return students;
    }

    public Optional<Student> findById(String id) {
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Student> searchByName(String namePart) {
        List<Student> results = new ArrayList<>();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(namePart.toLowerCase())) {
                results.add(s);
            }
        }
        return results;
    }

    public List<Student> searchBySkill(String skillName) {
        List<Student> results = new ArrayList<>();
        for (Student s : students) {
            if (s.getSkillNames().contains(skillName.toLowerCase())) {
                results.add(s);
            }
        }
        return results;
    }

    public boolean updateStudentAvailability(String id, String newAvailability) {
        Optional<Student> found = findById(id);
        found.ifPresent(s -> s.setAvailability(newAvailability));
        return found.isPresent();
    }

    public boolean deleteStudent(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public int count() {
        return students.size();
    }
}
