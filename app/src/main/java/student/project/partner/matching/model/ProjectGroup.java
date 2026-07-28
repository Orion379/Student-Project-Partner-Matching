package student.project.partner.matching.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** A formed group of students working on a project together. */
public class ProjectGroup {

    private final String groupId;
    private final int capacity;
    private final List<Student> members;

    public ProjectGroup(String groupId, int capacity) {
        this.groupId = groupId;
        this.capacity = capacity;
        this.members = new ArrayList<>();
    }

    public String getGroupId() {
        return groupId;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<Student> getMembers() {
        return members;
    }

    public boolean isFull() {
        return members.size() >= capacity;
    }

    public void addMember(Student student) {
        if (isFull()) {
            throw new IllegalStateException("Group " + groupId + " is already full.");
        }
        members.add(student);
        student.setMatched(true);
    }

    /** Union of all distinct skills covered across the whole group. */
    public Set<String> getCombinedSkillNames() {
        Set<String> combined = new LinkedHashSet<>();
        for (Student s : members) {
            combined.addAll(s.getSkillNames());
        }
        return combined;
    }

    public String getGroupSkillSummary() {
        return "Group " + groupId + " covers skills: " + getCombinedSkillNames();
    }

    @Override
    public String toString() {
        return "Group " + groupId + " (" + members.size() + "/" + capacity + " members): " + members;
    }
}
