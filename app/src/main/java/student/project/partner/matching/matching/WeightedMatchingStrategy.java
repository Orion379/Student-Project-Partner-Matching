package student.project.partner.matching.matching;

import java.util.HashSet;
import java.util.Set;
import student.project.partner.matching.model.MatchHistory;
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

    private double skillDiversityScore(Student a, Student b) {
        Set<String> union = new HashSet<>(a.getSkillNames());
        union.addAll(b.getSkillNames());
        Set<String> intersection = new HashSet<>(a.getSkillNames());
        intersection.retainAll(b.getSkillNames());
        return union.size() - intersection.size();
    }

    private double sharedPreferenceScore(Student a, Student b) {
        Set<String> prefsA = new HashSet<>(a.getPreferences());
        Set<String> prefsB = new HashSet<>(b.getPreferences());
        prefsA.retainAll(prefsB);
        return prefsA.size();
    }

    private boolean sameAvailability(Student a, Student b) {
        return a.getAvailability() != null
                && a.getAvailability().equalsIgnoreCase(b.getAvailability());
    }
}
