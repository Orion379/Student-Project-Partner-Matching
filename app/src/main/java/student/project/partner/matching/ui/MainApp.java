package student.project.partner.matching.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import student.project.partner.matching.matching.GroupManager;
import student.project.partner.matching.model.MatchHistory;
import student.project.partner.matching.service.FeedbackManager;
import student.project.partner.matching.service.StudentManager;

/**
 * Application entry point. Only responsible for wiring shared services
 * (StudentManager, GroupManager, FeedbackManager) into each tab/view,
 * loading the visual theme, and starting the JavaFX window. No business
 * logic lives here.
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

        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 960, 640);
        scene.getStylesheets().add(getClass().getResource("/app.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Student Project Partner Matching System");
        stage.show();
    }

    /** Simple branded header bar sitting above the tabs. Purely cosmetic. */
    private VBox buildHeader() {
        Label title = new Label("Student Project Partner Matching");
        title.getStyleClass().add("app-header-title");

        Label subtitle = new Label("Register students, form balanced project groups, and track how well the matches worked out");
        subtitle.getStyleClass().add("app-header-subtitle");

        VBox header = new VBox(2, title, subtitle);
        header.setPadding(new Insets(0));
        header.getStyleClass().add("app-header");
        return header;
    }

    private Tab makeTab(String title, javafx.scene.Node content) {
        return new Tab(title, content);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
