package student.project.partner.matching.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import student.project.partner.matching.model.Availability;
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

    /**
     * Updates an existing student's editable fields in place.
     * Skills and preferences are fully replaced (simplest predictable behavior
     * for a form-based UI: whatever the user submits becomes the new list).
     */
    public boolean updateStudent(String id, String newName, Availability newAvailability,
            List<student.project.partner.matching.model.Skill> newSkills,
            List<String> newPreferences) {
        Optional<Student> found = findById(id);
        if (found.isEmpty()) {
            return false;
        }
        Student s = found.get();
        s.setName(newName);
        s.setAvailability(newAvailability);
        s.getSkills().clear();
        s.getSkills().addAll(newSkills);
        s.getPreferences().clear();
        s.getPreferences().addAll(newPreferences);
        return true;
    }

    public boolean deleteStudent(String id) {
        return students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public int count() {
        return students.size();
    }

    /**
     * Generates the next unused ID in the form S001, S002, ...
     * Looks at the highest existing numeric suffix rather than just
     * using count(), so it stays correct even after deletions.
     */
    public String generateNextId() {
        int highest = 0;
        for (Student s : students) {
            String digits = s.getId().replaceAll("\\D", "");
            if (!digits.isEmpty()) {
                highest = Math.max(highest, Integer.parseInt(digits));
            }
        }
        return String.format("S%03d", highest + 1);
    }
}