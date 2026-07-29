package student.project.partner.matching.exceptions;

/**
 * Thrown when trying to add a member to a ProjectGroup that has already
 * reached its capacity. Checked so the matching algorithm and any UI code
 * calling addMember() must explicitly decide how to handle an over-full group,
 * instead of it failing silently or crashing the whole matching run.
 */
public class GroupFullException extends Exception {

    public GroupFullException(String groupId, int capacity) {
        super("Group " + groupId + " is already full (capacity " + capacity + ").");
    }
}
