package student.project.partner.matching.matching;

import java.util.ArrayList;
import java.util.List;
import student.project.partner.matching.model.ProjectGroup;
import student.project.partner.matching.model.Student;

/**
 * Shared greedy grouping algorithm used by all strategies.
 * Subclasses only need to define HOW two students are scored (pairScore);
 * this class handles turning those scores into actual groups.
 *
 * This is a template-method style abstract class -> demonstrates
 * abstraction + inheritance alongside the interface-based polymorphism
 * in MatchingStrategy.
 */
public abstract class AbstractMatchingStrategy implements MatchingStrategy {

    @Override
    public List<ProjectGroup> formGroups(List<Student> students, int groupSize) {
        if (groupSize < 2) {
            throw new IllegalArgumentException("Group size must be at least 2.");
        }

        List<Student> pool = new ArrayList<>();
        for (Student s : students) {
            if (!s.isMatched()) {
                pool.add(s);
            }
        }

        List<ProjectGroup> groups = new ArrayList<>();
        int groupCounter = 1;

        while (pool.size() >= groupSize) {
            ProjectGroup group = new ProjectGroup("G" + groupCounter++, groupSize);

            // Step 1: seed the group with the best-scoring pair in the remaining pool.
            Student[] bestPair = findBestPair(pool);
            addMemberSafely(group, bestPair[0]);
            addMemberSafely(group, bestPair[1]);
            pool.remove(bestPair[0]);
            pool.remove(bestPair[1]);

            // Step 2: repeatedly add whoever best matches the group so far.
            while (!group.isFull() && !pool.isEmpty()) {
                Student next = findBestFitForGroup(group, pool);
                addMemberSafely(group, next);
                pool.remove(next);
            }

            groups.add(group);
        }

        // Leftover students (fewer than groupSize remain): merge into the smallest
        // group
        // rather than leaving them unmatched. absorbExtraMember() raises that group's
        // capacity as it goes, so isFull()/toString() stay honest about the real size
        // instead of silently exceeding the original capacity.
        if (!pool.isEmpty() && !groups.isEmpty()) {
            for (Student leftover : new ArrayList<>(pool)) {
                ProjectGroup smallest = groups.get(0);
                for (ProjectGroup g : groups) {
                    if (g.getMembers().size() < smallest.getMembers().size()) {
                        smallest = g;
                    }
                }
                smallest.absorbExtraMember(leftover);
                pool.remove(leftover);
            }
        }

        return groups;
    }

    /*
     * addMember() is checked (GroupFullException) because callers outside this
     * class must consciously handle an over-full group. Inside this algorithm
     * that can never legitimately happen - isFull() is always checked first -
     * so a failure here means a bug in the algorithm itself, not a normal
     * runtime condition worth forcing every caller to handle.
     */
    private void addMemberSafely(ProjectGroup group, Student student) {
        try {
            group.addMember(student);
        } catch (student.project.partner.matching.exceptions.GroupFullException e) {
            throw new IllegalStateException("Grouping algorithm tried to overfill " + group.getGroupId(), e);
        }
    }

    private Student[] findBestPair(List<Student> pool) {
        Student bestA = pool.get(0);
        Student bestB = pool.get(1);
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < pool.size(); i++) {
            for (int j = i + 1; j < pool.size(); j++) {
                double score = pairScore(pool.get(i), pool.get(j));
                if (score > bestScore) {
                    bestScore = score;
                    bestA = pool.get(i);
                    bestB = pool.get(j);
                }
            }
        }
        return new Student[] { bestA, bestB };
    }

    private Student findBestFitForGroup(ProjectGroup group, List<Student> pool) {
        Student best = pool.get(0);
        double bestAvg = Double.NEGATIVE_INFINITY;

        for (Student candidate : pool) {
            double total = 0;
            for (Student member : group.getMembers()) {
                total += pairScore(candidate, member);
            }
            double avg = total / group.getMembers().size();
            if (avg > bestAvg) {
                bestAvg = avg;
                best = candidate;
            }
        }
        return best;
    }
}
