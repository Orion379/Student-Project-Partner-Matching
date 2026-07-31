package student.project.partner.matching.ui;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.matching.MatchingStrategy;
import student.project.partner.matching.matching.PreferenceBasedMatchingStrategy;
import student.project.partner.matching.matching.SkillBasedMatchingStrategy;
import student.project.partner.matching.matching.WeightedMatchingStrategy;
import student.project.partner.matching.model.MatchHistory;
import student.project.partner.matching.model.ProjectGroup;
import student.project.partner.matching.service.StudentManager;

/** Lets the user choose a matching strategy, run it, and see the resulting groups. */
public class MatchingView {

    private final StudentManager studentManager;
    private final GroupManager groupManager;
    private final MatchHistory matchHistory;
    private final ListView<String> resultsView = new ListView<>();

    public MatchingView(StudentManager studentManager, GroupManager groupManager, MatchHistory matchHistory) {
        this.studentManager = studentManager;
        this.groupManager = groupManager;
        this.matchHistory = matchHistory;
    }

    public VBox getView() {
        ComboBox<MatchingStrategy> strategyBox = new ComboBox<>(FXCollections.observableArrayList(
                new SkillBasedMatchingStrategy(),
                new PreferenceBasedMatchingStrategy(),
                new WeightedMatchingStrategy(0.5, 0.3, 0.2, matchHistory)
        ));
        strategyBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(MatchingStrategy strategy) {
                return strategy == null ? "" : strategy.getStrategyName();
            }

            @Override
            public MatchingStrategy fromString(String string) {
                return null; // not needed, ComboBox is not editable
            }
        });
        strategyBox.getSelectionModel().selectFirst();

        Spinner<Integer> groupSizeSpinner = new Spinner<>(2, 10, 3);
        Button runButton = new Button("Run Matching");
        runButton.getStyleClass().add("btn-primary");

        runButton.setOnAction(e -> {
            MatchingStrategy selected = strategyBox.getValue();
            if (selected == null) {
                showError("Choose a matching strategy first.");
                return;
            }
            try {
                List<ProjectGroup> groups = groupManager.runMatching(
                        selected, studentManager.getAllStudents(), groupSizeSpinner.getValue());
                resultsView.getItems().clear();
                for (ProjectGroup g : groups) {
                    resultsView.getItems().add(g.toString());
                    resultsView.getItems().add("   " + g.getGroupSkillSummary());
                }
                if (groups.isEmpty()) {
                    resultsView.getItems().add("Not enough unmatched students to form a group of this size.");
                }
            } catch (IllegalArgumentException ex) {
                showError("Invalid matching settings: " + ex.getMessage());
            } catch (IllegalStateException ex) {
                showError("Matching algorithm error: " + ex.getMessage());
            }
        });

        HBox controls = new HBox(12,
                new Label("Strategy:"), strategyBox,
                new Label("Group size:"), groupSizeSpinner,
                runButton);
        controls.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        controls.getStyleClass().add("card");

        Label resultsLabel = new Label("Formed Groups");
        resultsLabel.getStyleClass().add("section-title");
        resultsView.getStyleClass().add("list-view");

        VBox layout = new VBox(14, controls, resultsLabel, resultsView);
        VBox.setVgrow(resultsView, javafx.scene.layout.Priority.ALWAYS);
        layout.setPadding(new Insets(16));
        return layout;
    }

    private void showError(String message) {
        new Alert(AlertType.ERROR, message).showAndWait();
    }
}
