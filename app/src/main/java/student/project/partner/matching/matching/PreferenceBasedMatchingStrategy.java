package student.project.partner.matching.matching;

import java.util.HashSet;
import java.util.Set;
import student.project.partner.matching.model.Student;

/**
 * Pairs students who share interests/topics, so the group is motivated
 * by working on something everyone actually wants to build.
 */
public class PreferenceBasedMatchingStrategy extends AbstractMatchingStrategy {

    @Override
    public String getStrategyName() {
        return "Preference-Based (Shared Interests)";
    }

    @Override
    public double pairScore(Student a, Student b) {
        Set<String> prefsA = new HashSet<>();
        for (String p : a.getPreferences()) {
            prefsA.add(p.toLowerCase());
        }
        Set<String> prefsB = new HashSet<>();
        for (String p : b.getPreferences()) {
            prefsB.add(p.toLowerCase());
        }

        prefsA.retainAll(prefsB); // now the intersection
        return prefsA.size();
    }
}
