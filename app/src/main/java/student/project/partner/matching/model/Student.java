package student.project.partner.matching.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* A registered student. Extends Person (inheritance) and overrides
 * displayInfo() (polymorphism).
 *
 * Encapsulation note: getSkills()/getPreferences() return unmodifiable
 * copies, not the live internal lists. Callers that need to change a
 * student's skills/preferences must go through addSkill()/addPreference()
 * or clearSkills()/clearPreferences() - never through the getter.
 */
public class Student extends Person {

    private final List<Skill> skills;
    private final List<String> preferences; // topics/interests, e.g. "Mobile Apps"
    private Availability availability;
    private boolean matched;

    public Student(String id, String name, Availability availability) {
        super(id, name);
        this.skills = new ArrayList<>();
        this.preferences = new ArrayList<>();
        this.availability = availability == null ? Availability.FLEXIBLE_ANYTIME : availability;
        this.matched = false;
    }

    // Read-only view of this student's skills. Use addSkill()/clearSkills() to
    // modify.
    public List<Skill> getSkills() {
        return Collections.unmodifiableList(new ArrayList<>(skills));
    }

    public void addSkill(Skill skill) {
        if (skill == null)
            return;
        for (Skill existing : skills) {
            if (existing.sameSkillAs(skill)) {
                return; // already have this skill - ignore rather than silently duplicating it
            }
        }
        skills.add(skill);
    }

    public void clearSkills() {
        skills.clear();
    }

    // Read-only view of this student's preferences. Use
    // addPreference()/clearPreferences() to modify.
    public List<String> getPreferences() {
        return Collections.unmodifiableList(new ArrayList<>(preferences));
    }

    public void addPreference(String preference) {
        if (preference != null && !preference.isBlank()) {
            preferences.add(preference.trim());
        }
    }

    public void clearPreferences() {
        preferences.clear();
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

    // Skill names, lower-cased, for case-insensitive comparisons in
    // matching/search.
    public List<String> getSkillNames() {
        List<String> names = new ArrayList<>();
        for (Skill s : skills) {
            names.add(s.getName().toLowerCase());
        }
        return names;
    }

    // Preference names, lower-cased - mirrors getSkillNames() so comparisons are
    // consistent everywhere.
    public List<String> getPreferenceNames() {
        List<String> names = new ArrayList<>();
        for (String p : preferences) {
            names.add(p.toLowerCase());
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
