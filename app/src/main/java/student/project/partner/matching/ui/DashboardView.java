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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.service.FeedbackManager;
import student.project.partner.matching.service.Statistics;
import student.project.partner.matching.service.StudentManager;

// Visual summary: skill distribution chart + key numbers, shown as stat cards. 
public class DashboardView {

    private final StudentManager studentManager;
    private final GroupManager groupManager;
    private final FeedbackManager feedbackManager;
    private final Statistics statistics = new Statistics();

    // Each stat is a (big value / small caption) pair - same underlying numbers as
    // before,
    // just displayed as two labels instead of one combined string.
    private final Label totalStudentsValue = new Label();
    private final Label avgGroupSizeValue = new Label();
    private final Label hardToMatchValue = new Label();
    private final Label satisfactionValue = new Label();
    private final VBox chartContainer = new VBox();

    public DashboardView(StudentManager studentManager, GroupManager groupManager, FeedbackManager feedbackManager) {
        this.studentManager = studentManager;
        this.groupManager = groupManager;
        this.feedbackManager = feedbackManager;
    }

    public VBox getView() {
        Button refreshButton = new Button("Refresh Dashboard");
        refreshButton.getStyleClass().add("btn-secondary");
        refreshButton.setOnAction(e -> refresh());

        HBox statCards = new HBox(14,
                statCard(totalStudentsValue, "Total Students", false),
                statCard(avgGroupSizeValue, "Average Group Size", false),
                statCard(hardToMatchValue, "Hard-to-Match Students", true),
                statCard(satisfactionValue, "Average Satisfaction", true));
        for (var node : statCards.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        Label chartTitle = new Label("Skill Distribution");
        chartTitle.getStyleClass().add("section-title");

        VBox chartCard = new VBox(8, chartTitle, chartContainer);
        chartCard.getStyleClass().add("card");

        VBox layout = new VBox(16, refreshButton, statCards, chartCard);
        layout.setPadding(new Insets(16));
        refresh();
        return layout;
    }

    /** One stat card: a big value on top, a small grey caption underneath. */
    private VBox statCard(Label valueLabel, String caption, boolean accent) {
        valueLabel.getStyleClass().add("stat-value");
        if (accent) {
            valueLabel.getStyleClass().add("stat-value-accent");
        }
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-label");

        VBox card = new VBox(4, valueLabel, captionLabel);
        card.getStyleClass().add("stat-card");
        return card;
    }

    // Public so MainApp can call this automatically when the Dashboard tab is
    // selected.
    public void refresh() {
        var students = studentManager.getAllStudents();
        var groups = groupManager.getCurrentGroups();

        totalStudentsValue.setText(String.valueOf(students.size()));
        avgGroupSizeValue.setText(String.format("%.1f", statistics.averageGroupSize(groups)));
        hardToMatchValue.setText(String.valueOf(statistics.hardToMatchStudents(students).size()));

        double satisfaction = statistics.averageSatisfaction(feedbackManager, groups);
        satisfactionValue.setText(satisfaction < 0 ? "-" : String.format("%.1f / 5", satisfaction));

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
        chart.setAnimated(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (var entry : skillFrequency.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        chart.setData(FXCollections.observableArrayList(series));
        return chart;
    }
}
