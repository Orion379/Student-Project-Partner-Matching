package student.project.partner.matching.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Remembers which student ID pairs have already been grouped together,
 * so future matching rounds can avoid repeating the same pairing.
 */
public class MatchHistory {

    // stored as "id1|id2" with ids sorted so order doesn't matter
    private final Set<String> pastPairs = new HashSet<>();

    public void recordGroup(ProjectGroup group) {
        var members = group.getMembers();
        for (int i = 0; i < members.size(); i++) {
            for (int j = i + 1; j < members.size(); j++) {
                pastPairs.add(pairKey(members.get(i).getId(), members.get(j).getId()));
            }
        }
    }

    public boolean werePreviouslyGrouped(Student a, Student b) {
        return pastPairs.contains(pairKey(a.getId(), b.getId()));
    }

    private String pairKey(String id1, String id2) {
        return id1.compareTo(id2) <= 0 ? id1 + "|" + id2 : id2 + "|" + id1;
    }

    public int totalPastPairs() {
        return pastPairs.size();
    }
}
