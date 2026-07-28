package student.project.partner.matching.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import student.project.partner.matching.model.Availability;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;

/**
 * Bulk-imports students from a CSV file.
 * Expected format per line (semicolons separate multi-value fields):
 * id,name,availability,skill1:LEVEL;skill2:LEVEL,preference1;preference2
 * availability must be one of: WEEKDAYS_MORNING, WEEKDAYS_AFTERNOON,
 * WEEKDAYS_EVENING, WEEKENDS, FLEXIBLE_ANYTIME
 * Example:
 * S010,Meron Tesfaye,WEEKENDS,Java:ADVANCED;CSS:BEGINNER,Mobile Apps;AI
 */
public class CsvImporter {

    public List<Student> importFromFile(String filePath) throws IOException {
        List<Student> imported = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    imported.add(parseLine(line));
                } catch (Exception e) {
                    System.out.println("Skipped malformed CSV line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return imported;
    }

    private Student parseLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 3) {
            throw new IllegalArgumentException("Expected at least id,name,availability");
        }

        String id = parts[0].trim();
        String name = parts[1].trim();
        Availability availability = Availability.valueOf(parts[2].trim().toUpperCase());

        Student student = new Student(id, name, availability);

        if (parts.length > 3 && !parts[3].isBlank()) {
            for (String skillEntry : parts[3].split(";")) {
                String[] skillParts = skillEntry.split(":");
                String skillName = skillParts[0].trim();
                SkillLevel level = skillParts.length > 1
                        ? SkillLevel.valueOf(skillParts[1].trim().toUpperCase())
                        : SkillLevel.BEGINNER;
                student.addSkill(new Skill(skillName, level));
            }
        }

        if (parts.length > 4 && !parts[4].isBlank()) {
            for (String pref : parts[4].split(";")) {
                student.addPreference(pref.trim());
            }
        }

        return student;
    }
}
