package student.project.partner.matching.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import student.project.partner.matching.exceptions.GroupFullException;

/** A formed group of students working on a project together. */
public class ProjectGroup {

    private final String groupId;
    private int capacity; // not final: absorbExtraMember() can raise it for leftover students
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

    /** Read-only view of the members. Use addMember()/absorbExtraMember() to modify. */
    public List<Student> getMembers() {
        return Collections.unmodifiableList(new ArrayList<>(members));
    }

    public boolean isFull() {
        return members.size() >= capacity;
    }

    public void addMember(Student student) throws GroupFullException {
        if (isFull()) {
            throw new GroupFullException(groupId, capacity);
        }
        members.add(student);
        student.setMatched(true);
    }

    /**
     * Adds a member even if the group is already "full", and raises the
     * capacity to match. Used only for leftover students who don't form a
     * full group of their own - so toString()/isFull() stay honest instead
     * of silently going over capacity (e.g. never prints "3/3 members" for
     * a group that actually has 5 people in it).
     */
    public void absorbExtraMember(Student student) {
        members.add(student);
        student.setMatched(true);
        if (members.size() > capacity) {
            capacity = members.size();
        }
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
