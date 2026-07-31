package student.project.partner.matching.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.model.Feedback;
import student.project.partner.matching.service.FeedbackManager;

/** Lets a student submit a rating + comment about a groupmate. */
public class FeedbackView {

    private final GroupManager groupManager;
    private final FeedbackManager feedbackManager;

    public FeedbackView(GroupManager groupManager, FeedbackManager feedbackManager) {
        this.groupManager = groupManager;
        this.feedbackManager = feedbackManager;
    }

    public VBox getView() {
        TextField groupIdField = new TextField();
        TextField fromIdField = new TextField();
        TextField aboutIdField = new TextField();
        Slider ratingSlider = new Slider(1, 5, 3);
        ratingSlider.setShowTickLabels(true);
        ratingSlider.setShowTickMarks(true);
        ratingSlider.setMajorTickUnit(1);
        ratingSlider.setSnapToTicks(true);
        TextArea commentArea = new TextArea();
        commentArea.setPrefRowCount(3);

        Button submitButton = new Button("Submit Feedback");
        submitButton.getStyleClass().add("btn-primary");
        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("hint-text");

        submitButton.setOnAction(e -> {
            try {
                Feedback feedback = new Feedback(
                        fromIdField.getText().trim(),
                        aboutIdField.getText().trim(),
                        groupIdField.getText().trim(),
                        (int) ratingSlider.getValue(),
                        commentArea.getText().trim());
                feedbackManager.submitFeedback(feedback);
                statusLabel.setText("Feedback submitted. Current group satisfaction: "
                        + feedbackManager.groupSatisfactionScore(groupIdField.getText().trim()));
                fromIdField.clear();
                aboutIdField.clear();
                commentArea.clear();
            } catch (Exception ex) {
                new Alert(AlertType.ERROR, "Could not submit feedback: " + ex.getMessage()).showAndWait();
            }
        });

        GridPane form = new GridPane();
        form.getStyleClass().add("card");
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Group ID:"), groupIdField);
        form.addRow(1, new Label("Your Student ID:"), fromIdField);
        form.addRow(2, new Label("Groupmate's ID:"), aboutIdField);
        form.addRow(3, new Label("Rating (1-5):"), ratingSlider);
        form.addRow(4, new Label("Comment:"), commentArea);

        VBox layout = new VBox(14, form, submitButton, statusLabel);
        layout.setPadding(new Insets(16));
        return layout;
    }
}
