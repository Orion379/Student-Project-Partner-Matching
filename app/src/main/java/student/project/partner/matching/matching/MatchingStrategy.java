package student.project.partner.matching.matching;

import java.util.List;
import student.project.partner.matching.model.ProjectGroup;
import student.project.partner.matching.model.Student;

/**
 * Contract implemented by every matching algorithm.
 * Different implementations plug in interchangeably -> polymorphism.
 */
public interface MatchingStrategy {

    /** Human-readable name shown in the UI dropdown. */
    String getStrategyName();

    /** Compatibility score between two students under this strategy. Higher = better pairing. */
    double pairScore(Student a, Student b);

    /** Groups all unmatched students into ProjectGroups of the given size. */
    List<ProjectGroup> formGroups(List<Student> students, int groupSize);
}
