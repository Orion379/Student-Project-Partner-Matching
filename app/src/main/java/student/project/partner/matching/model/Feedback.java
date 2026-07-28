package student.project.partner.matching.model;

/** One student's rating of a groupmate after working together. */
public class Feedback {

    private final String fromStudentId;
    private final String aboutStudentId;
    private final String groupId;
    private final int rating; // 1-5
    private final String comment;

    public Feedback(String fromStudentId, String aboutStudentId, String groupId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        this.fromStudentId = fromStudentId;
        this.aboutStudentId = aboutStudentId;
        this.groupId = groupId;
        this.rating = rating;
        this.comment = comment == null ? "" : comment;
    }

    public String getFromStudentId() {
        return fromStudentId;
    }

    public String getAboutStudentId() {
        return aboutStudentId;
    }

    public String getGroupId() {
        return groupId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    @Override
    public String toString() {
        return fromStudentId + " -> " + aboutStudentId + " (Group " + groupId + "): " + rating + "/5 - " + comment;
    }
}
