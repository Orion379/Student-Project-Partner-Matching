package student.project.partner.matching.service;

import java.util.ArrayList;
import java.util.List;
import student.project.partner.matching.model.Feedback;

/** Stores peer feedback and turns it into per-group satisfaction scores. */
public class FeedbackManager {

    private final List<Feedback> allFeedback = new ArrayList<>();

    public void submitFeedback(Feedback feedback) {
        allFeedback.add(feedback);
    }

    public List<Feedback> getFeedbackForGroup(String groupId) {
        List<Feedback> results = new ArrayList<>();
        for (Feedback f : allFeedback) {
            if (f.getGroupId().equalsIgnoreCase(groupId)) {
                results.add(f);
            }
        }
        return results;
    }

    /** Average rating (1-5) for a given group, or -1 if no feedback exists yet. */
    public double groupSatisfactionScore(String groupId) {
        List<Feedback> forGroup = getFeedbackForGroup(groupId);
        if (forGroup.isEmpty()) {
            return -1;
        }
        int total = 0;
        for (Feedback f : forGroup) {
            total += f.getRating();
        }
        return (double) total / forGroup.size();
    }

    /** Read-only view of all feedback ever submitted. */
    public List<Feedback> getAllFeedback() {
        return java.util.Collections.unmodifiableList(new ArrayList<>(allFeedback));
    }
}
