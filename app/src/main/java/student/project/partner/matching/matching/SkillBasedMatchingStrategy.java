package student.project.partner.matching.matching;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import student.project.partner.matching.model.Student;

/**
 * Pairs students with DIFFERENT skills so each group covers more ground
 * (e.g. one coder + one designer + one writer beats three coders).
 */
public class SkillBasedMatchingStrategy extends AbstractMatchingStrategy {

    @Override
    public String getStrategyName() {
        return "Skill-Based (Diversity)";
    }

    @Override
    public double pairScore(Student a, Student b) {
        Set<String> union = new HashSet<>(a.getSkillNames());
        union.addAll(b.getSkillNames());

        Set<String> intersection = new HashSet<>(a.getSkillNames());
        intersection.retainAll(b.getSkillNames());

        // More combined coverage, less redundancy = higher score.
        return union.size() - intersection.size();
    }
}
