package student.project.partner.matching.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import student.project.partner.matching.exceptions.DuplicateStudentException;
import student.project.partner.matching.exceptions.StudentNotFoundException;
import student.project.partner.matching.model.Availability;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.Student;

/** Owns the in-memory list of students and all CRUD + search operations. */
public class StudentManager {

    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) throws DuplicateStudentException {
        if (findById(student.getId()).isPresent()) {
            throw new DuplicateStudentException(student.getId());
        }
        students.add(student);
    }

    /** Read-only view of all students. Use addStudent()/deleteStudent()/updateStudent() to modify. */
    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(new ArrayList<>(students));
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
     * Skills and preferences are fully replaced via clearSkills()/clearPreferences()
     * plus addSkill()/addPreference() - never through a leaked live list.
     */
    public void updateStudent(String id, String newName, Availability newAvailability,
                               List<Skill> newSkills, List<String> newPreferences)
            throws StudentNotFoundException {
        Student s = findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        s.setName(newName);
        s.setAvailability(newAvailability);
        s.clearSkills();
        for (Skill skill : newSkills) {
            s.addSkill(skill);
        }
        s.clearPreferences();
        for (String pref : newPreferences) {
            s.addPreference(pref);
        }
    }

    public void deleteStudent(String id) throws StudentNotFoundException {
        Student s = findById(id).orElseThrow(() -> new StudentNotFoundException(id));
        students.remove(s);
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

    /** Sorts the roster alphabetically by name (in place). */
    public void sortByName() {
        students.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
    }

    /** Sorts the roster by number of skills, most skilled first (in place). */
    public void sortBySkillCount() {
        students.sort(Comparator.comparingInt((Student s) -> s.getSkills().size()).reversed());
    }
}
