package student.project.partner.matching.ui;

import java.util.Map;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.service.FeedbackManager;
import student.project.partner.matching.service.Statistics;
import student.project.partner.matching.service.StudentManager;

/** Visual summary: skill distribution chart + key numbers. */
public class DashboardView {

    private final StudentManager studentManager;
    private final GroupManager groupManager;
    private final FeedbackManager feedbackManager;
    private final Statistics statistics = new Statistics();

    private final Label totalStudentsLabel = new Label();
    private final Label avgGroupSizeLabel = new Label();
    private final Label hardToMatchLabel = new Label();
    private final Label satisfactionLabel = new Label();
    private final VBox chartContainer = new VBox();

    public DashboardView(StudentManager studentManager, GroupManager groupManager, FeedbackManager feedbackManager) {
        this.studentManager = studentManager;
        this.groupManager = groupManager;
        this.feedbackManager = feedbackManager;
    }

    public VBox getView() {
        Button refreshButton = new Button("Refresh Dashboard");
        refreshButton.setOnAction(e -> refresh());

        VBox layout = new VBox(10, refreshButton,
                totalStudentsLabel, avgGroupSizeLabel, hardToMatchLabel, satisfactionLabel,
                new Label("Skill Distribution:"), chartContainer);
        layout.setPadding(new Insets(10));
        refresh();
        return layout;
    }

    /** Public so MainApp can call this automatically when the Dashboard tab is selected. */
    public void refresh() {
        var students = studentManager.getAllStudents();
        var groups = groupManager.getCurrentGroups();

        totalStudentsLabel.setText("Total students: " + students.size());
        avgGroupSizeLabel.setText(String.format("Average group size: %.1f", statistics.averageGroupSize(groups)));
        hardToMatchLabel.setText("Hard-to-match students: " + statistics.hardToMatchStudents(students).size());

        double satisfaction = statistics.averageSatisfaction(feedbackManager, groups);
        satisfactionLabel.setText(satisfaction < 0
                ? "Average group satisfaction: no feedback yet"
                : String.format("Average group satisfaction: %.1f / 5", satisfaction));

        chartContainer.getChildren().setAll(buildSkillChart(students.isEmpty()
                ? Map.of()
                : statistics.skillFrequency(students)));
    }

    private BarChart<String, Number> buildSkillChart(Map<String, Integer> skillFrequency) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Students per Skill");
        chart.setLegendVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (var entry : skillFrequency.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        chart.setData(FXCollections.observableArrayList(series));
        return chart;
    }
}
