package student.project.partner.matching.matching;

import java.util.ArrayList;
import java.util.List;
import student.project.partner.matching.model.MatchHistory;
import student.project.partner.matching.model.ProjectGroup;
import student.project.partner.matching.model.Student;

/** Orchestrates a matching run: picks a strategy, forms groups, records history. */
public class GroupManager {

    private final List<ProjectGroup> currentGroups = new ArrayList<>();
    private final MatchHistory matchHistory = new MatchHistory();

    public List<ProjectGroup> runMatching(MatchingStrategy strategy, List<Student> students, int groupSize) {
        currentGroups.clear();
        List<ProjectGroup> result = strategy.formGroups(students, groupSize);
        currentGroups.addAll(result);
        for (ProjectGroup g : result) {
            matchHistory.recordGroup(g);
        }
        return currentGroups;
    }

    public List<ProjectGroup> getCurrentGroups() {
        return currentGroups;
    }

    public MatchHistory getMatchHistory() {
        return matchHistory;
    }
}
