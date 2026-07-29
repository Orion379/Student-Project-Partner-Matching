package student.project.partner.matching.model;

/**
 * Represents one skill a student has, e.g. ("Java", ADVANCED).
 * Kept as its own class (instead of a plain String) so skill level
 * can factor into matching: WeightedMatchingStrategy weights uniquely-covered
 * ADVANCED skills higher than BEGINNER ones.
 */
public class Skill {

    private String name;
    private SkillLevel level;

    public Skill(String name, SkillLevel level) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        this.name = name.trim();
        this.level = level == null ? SkillLevel.BEGINNER : level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Skill name cannot be empty.");
        }
        this.name = name.trim();
    }

    public SkillLevel getLevel() {
        return level;
    }

    public void setLevel(SkillLevel level) {
        this.level = level;
    }

    /** Two skills are considered "the same skill" if the names match, ignoring case. */
    public boolean sameSkillAs(Skill other) {
        return other != null && this.name.equalsIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return name + " (" + level + ")";
    }
}
