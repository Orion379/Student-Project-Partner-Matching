package student.project.partner.matching.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import student.project.partner.matching.model.Availability;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;

/*Saves/loads students to a simple pipe-delimited text file so data
 * persists between application runs. Reuses the same line shape as CsvImporter
 * but is a separate class since its responsibility (persistence) differs
 * from bulk-importing external data.
 */
public class FileHandler {

    public void saveStudents(List<Student> students, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Student s : students) {
                StringJoiner skillJoiner = new StringJoiner(";");
                for (Skill skill : s.getSkills()) {
                    skillJoiner.add(skill.getName() + ":" + skill.getLevel());
                }
                StringJoiner prefJoiner = new StringJoiner(";");
                for (String p : s.getPreferences()) {
                    prefJoiner.add(p);
                }

                String line = String.join(",",
                        s.getId(), s.getName(), s.getAvailability().name(),
                        skillJoiner.toString(), prefJoiner.toString());
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public ImportResult loadStudents(String filePath) throws IOException {
        List<Student> students = new ArrayList<>();
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank())
                    continue;
                try {
                    students.add(parseLine(line));
                } catch (RuntimeException e) {
                    skipped++;
                }
            }
        }
        return new ImportResult(students, skipped);
    }

    private Student parseLine(String line) {
        String[] parts = line.split(",", -1);
        Availability availability = parts.length > 2 && !parts[2].isBlank()
                ? Availability.valueOf(parts[2])
                : Availability.FLEXIBLE_ANYTIME;
        Student s = new Student(parts[0], parts[1], availability);

        if (parts.length > 3 && !parts[3].isBlank()) {
            for (String skillEntry : parts[3].split(";")) {
                String[] sp = skillEntry.split(":");
                SkillLevel level = sp.length > 1 ? SkillLevel.valueOf(sp[1]) : SkillLevel.BEGINNER;
                s.addSkill(new Skill(sp[0], level));
            }
        }
        if (parts.length > 4 && !parts[4].isBlank()) {
            for (String pref : parts[4].split(";")) {
                s.addPreference(pref);
            }
        }
        return s;
    }
}
