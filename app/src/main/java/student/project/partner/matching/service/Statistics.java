package student.project.partner.matching.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import student.project.partner.matching.model.ProjectGroup;
import student.project.partner.matching.model.Student;

// Computes summary numbers shown on the dashboard. 
public class Statistics {

    // Counts how many students listed each skill (for the skill-distribution
    // chart).
    public Map<String, Integer> skillFrequency(List<Student> students) {
        Map<String, Integer> frequency = new HashMap<>();
        for (Student s : students) {
            for (String skillName : s.getSkillNames()) {
                frequency.merge(skillName, 1, Integer::sum);
            }
        }
        return frequency;
    }

    public double averageGroupSize(List<ProjectGroup> groups) {
        if (groups.isEmpty())
            return 0;
        int total = 0;
        for (ProjectGroup g : groups) {
            total += g.getMembers().size();
        }
        return (double) total / groups.size();
    }

    // Students with no meaningful skill/preference overlap with anyone -> flagged
    // as hard to place.
    public List<Student> hardToMatchStudents(List<Student> students) {
        List<Student> flagged = new ArrayList<>();
        for (Student s : students) {
            boolean hasAnyOverlap = false;
            for (Student other : students) {
                if (other == s)
                    continue;
                boolean skillOverlap = !java.util.Collections.disjoint(s.getSkillNames(), other.getSkillNames());
                boolean prefOverlap = !java.util.Collections.disjoint(s.getPreferenceNames(),
                        other.getPreferenceNames());
                if (skillOverlap || prefOverlap) {
                    hasAnyOverlap = true;
                    break;
                }
            }
            if (!hasAnyOverlap) {
                flagged.add(s);
            }
        }
        return flagged;
    }

    public double averageSatisfaction(FeedbackManager feedbackManager, List<ProjectGroup> groups) {
        List<Double> scores = new ArrayList<>();
        for (ProjectGroup g : groups) {
            double score = feedbackManager.groupSatisfactionScore(g.getGroupId());
            if (score >= 0) {
                scores.add(score);
            }
        }
        if (scores.isEmpty())
            return -1;
        double total = 0;
        for (double s : scores)
            total += s;
        return total / scores.size();
    }
}
