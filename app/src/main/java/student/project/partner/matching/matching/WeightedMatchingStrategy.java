package student.project.partner.matching.matching;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import student.project.partner.matching.model.MatchHistory;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;

/**
 * Combines skill diversity + shared interests + availability overlap into
 * one score using adjustable weights. Also consults MatchHistory to gently
 * discourage repeat pairings from earlier rounds.
 */
public class WeightedMatchingStrategy extends AbstractMatchingStrategy {

    private double skillWeight;
    private double preferenceWeight;
    private double availabilityWeight;
    private final MatchHistory history; // may be null if no history tracking is desired

    public WeightedMatchingStrategy(double skillWeight, double preferenceWeight,
                                     double availabilityWeight, MatchHistory history) {
        this.skillWeight = skillWeight;
        this.preferenceWeight = preferenceWeight;
        this.availabilityWeight = availabilityWeight;
        this.history = history;
    }

    public void setWeights(double skillWeight, double preferenceWeight, double availabilityWeight) {
        this.skillWeight = skillWeight;
        this.preferenceWeight = preferenceWeight;
        this.availabilityWeight = availabilityWeight;
    }

    @Override
    public String getStrategyName() {
        return "Weighted (Skill + Preference + Availability)";
    }

    @Override
    public double pairScore(Student a, Student b) {
        double skillScore = skillDiversityScore(a, b);
        double prefScore = sharedPreferenceScore(a, b);
        double availScore = sameAvailability(a, b) ? 1 : 0;

        double total = (skillScore * skillWeight)
                + (prefScore * preferenceWeight)
                + (availScore * availabilityWeight);

        // Discourage (not forbid) repeating a past pairing.
        if (history != null && history.werePreviouslyGrouped(a, b)) {
            total -= 2;
        }
        return total;
    }

    /**
     * Skills only one of the two students has are worth more the more advanced
     * they are (a uniquely-covered ADVANCED skill matters more than a BEGINNER
     * one). Skills BOTH students already have are redundant coverage, so each
     * shared skill counts against the score regardless of level.
     */
    private double skillDiversityScore(Student a, Student b) {
        Map<String, Skill> skillsA = skillsByName(a);
        Map<String, Skill> skillsB = skillsByName(b);

        double score = 0;
        for (Map.Entry<String, Skill> entry : skillsA.entrySet()) {
            if (skillsB.containsKey(entry.getKey())) {
                score -= 1; // redundant - both already cover this
            } else {
                score += levelWeight(entry.getValue().getLevel());
            }
        }
        for (Map.Entry<String, Skill> entry : skillsB.entrySet()) {
            if (!skillsA.containsKey(entry.getKey())) {
                score += levelWeight(entry.getValue().getLevel());
            }
        }
        return score;
    }

    private Map<String, Skill> skillsByName(Student s) {
        Map<String, Skill> byName = new HashMap<>();
        for (Skill skill : s.getSkills()) {
            byName.put(skill.getName().toLowerCase(), skill);
        }
        return byName;
    }

    private double levelWeight(SkillLevel level) {
        return switch (level) {
            case BEGINNER -> 1;
            case INTERMEDIATE -> 2;
            case ADVANCED -> 3;
        };
    }

    private double sharedPreferenceScore(Student a, Student b) {
        Set<String> prefsA = new HashSet<>(a.getPreferenceNames());
        Set<String> prefsB = new HashSet<>(b.getPreferenceNames());
        prefsA.retainAll(prefsB);
        return prefsA.size();
    }

    private boolean sameAvailability(Student a, Student b) {
        return a.getAvailability() != null && a.getAvailability() == b.getAvailability();
    }
}
