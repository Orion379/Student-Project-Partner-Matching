package student.project.partner.matching.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.model.MatchHistory;
import student.project.partner.matching.service.FeedbackManager;
import student.project.partner.matching.service.StudentManager;

/**
 * Application entry point. Only responsible for wiring shared services
 * (StudentManager, GroupManager, FeedbackManager) into each tab/view and
 * starting the JavaFX window. No business logic lives here.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        // Shared services, created once and passed into every view that needs them.
        StudentManager studentManager = new StudentManager();
        GroupManager groupManager = new GroupManager();
        FeedbackManager feedbackManager = new FeedbackManager();
        MatchHistory matchHistory = groupManager.getMatchHistory();

        StudentView studentView = new StudentView(studentManager);
        MatchingView matchingView = new MatchingView(studentManager, groupManager, matchHistory);
        FeedbackView feedbackView = new FeedbackView(groupManager, feedbackManager);
        DashboardView dashboardView = new DashboardView(studentManager, groupManager, feedbackManager);

        TabPane tabPane = new TabPane();
        Tab dashboardTab = makeTab("Dashboard", dashboardView.getView());
        tabPane.getTabs().addAll(
                makeTab("Students", studentView.getView()),
                makeTab("Matching", matchingView.getView()),
                makeTab("Feedback", feedbackView.getView()),
                dashboardTab
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Keep the dashboard numbers current without requiring a manual click every time.
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == dashboardTab) {
                dashboardView.refresh();
            }
        });

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setScene(scene);
        stage.setTitle("Student Project Partner Matching System");
        stage.show();
    }

    private Tab makeTab(String title, javafx.scene.Node content) {
        Tab tab = new Tab(title, content);
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
