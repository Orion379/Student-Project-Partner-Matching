package student.project.partner.matching.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A registered student. Extends Person (inheritance) and overrides
 * displayInfo() (polymorphism).
 */
public class Student extends Person {

    private List<Skill> skills;
    private List<String> preferences; // topics/interests, e.g. "Mobile Apps"
    private Availability availability;
    private boolean matched;

    public Student(String id, String name, Availability availability) {
        super(id, name);
        this.skills = new ArrayList<>();
        this.preferences = new ArrayList<>();
        this.availability = availability == null ? Availability.FLEXIBLE_ANYTIME : availability;
        this.matched = false;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void addSkill(Skill skill) {
        skills.add(skill);
    }

    public List<String> getPreferences() {
        return preferences;
    }

    public void addPreference(String preference) {
        if (preference != null && !preference.isBlank()) {
            preferences.add(preference.trim());
        }
    }

    public Availability getAvailability() {
        return availability;
    }

    public void setAvailability(Availability availability) {
        this.availability = availability;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }

    /** Convenience: skill names only, used heavily by matching strategies. */
    public List<String> getSkillNames() {
        List<String> names = new ArrayList<>();
        for (Skill s : skills) {
            names.add(s.getName().toLowerCase());
        }
        return names;
    }

    @Override
    public String displayInfo() {
        return String.format(
                "[%s] %s | Skills: %s | Interests: %s | Availability: %s | Matched: %s",
                getId(), getName(), skills, preferences, availability, matched ? "Yes" : "No");
    }

    @Override
    public String toString() {
        return getName() + " (" + getId() + ")";
    }
}
