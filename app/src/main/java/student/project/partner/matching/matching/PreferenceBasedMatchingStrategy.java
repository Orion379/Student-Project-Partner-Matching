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
        Set<String> prefsA = new HashSet<>(a.getPreferenceNames());
        Set<String> prefsB = new HashSet<>(b.getPreferenceNames());

        prefsA.retainAll(prefsB); // now the intersection
        return prefsA.size();
    }
}
