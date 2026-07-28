package student.project.partner.matching.ui;

import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;
import student.project.partner.matching.service.CsvImporter;
import student.project.partner.matching.service.StudentManager;

/** Handles registering, viewing, searching, updating, and deleting students. */
public class StudentView {

    private final StudentManager studentManager;
    private final ObservableList<String> displayList = FXCollections.observableArrayList();
    private final ListView<String> listView = new ListView<>(displayList);

    public StudentView(StudentManager studentManager) {
        this.studentManager = studentManager;
    }

    public BorderPane getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        root.setCenter(buildFormAndList());
        return root;
    }

    private VBox buildFormAndList() {
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField availabilityField = new TextField();
        TextField skillsField = new TextField(); // e.g. "Java:ADVANCED;CSS:BEGINNER"
        TextField preferencesField = new TextField(); // e.g. "Mobile Apps;AI"

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("ID:"), idField);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Availability:"), availabilityField);
        form.addRow(3, new Label("Skills (name:LEVEL;...):"), skillsField);
        form.addRow(4, new Label("Preferences (a;b;c):"), preferencesField);

        Button addButton = new Button("Add Student");
        Button deleteButton = new Button("Delete Selected");
        Button searchByNameButton = new Button("Search by Name");
        Button searchBySkillButton = new Button("Search by Skill");
        Button refreshButton = new Button("Show All");
        Button importCsvButton = new Button("Import CSV");

        addButton.setOnAction(e -> {
            try {
                Student student = new Student(idField.getText().trim(), nameField.getText().trim(),
                        availabilityField.getText().trim());
                parseSkillsInto(student, skillsField.getText());
                parsePreferencesInto(student, preferencesField.getText());
                studentManager.addStudent(student);
                refreshList(studentManager.getAllStudents());
                idField.clear();
                nameField.clear();
                availabilityField.clear();
                skillsField.clear();
                preferencesField.clear();
            } catch (Exception ex) {
                showError("Could not add student: " + ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a student from the list first.");
                return;
            }
            String id = selected.split("]")[0].replace("[", "").trim();
            studentManager.deleteStudent(id);
            refreshList(studentManager.getAllStudents());
        });

        searchByNameButton.setOnAction(e -> refreshList(studentManager.searchByName(nameField.getText().trim())));
        searchBySkillButton.setOnAction(e -> refreshList(studentManager.searchBySkill(skillsField.getText().trim())));
        refreshButton.setOnAction(e -> refreshList(studentManager.getAllStudents()));

        importCsvButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            var file = chooser.showOpenDialog(listView.getScene().getWindow());
            if (file != null) {
                try {
                    for (Student s : new CsvImporter().importFromFile(file.getAbsolutePath())) {
                        studentManager.addStudent(s);
                    }
                    refreshList(studentManager.getAllStudents());
                } catch (IOException ex) {
                    showError("CSV import failed: " + ex.getMessage());
                }
            }
        });

        HBox buttons = new HBox(8, addButton, deleteButton, searchByNameButton,
                searchBySkillButton, refreshButton, importCsvButton);
        buttons.setPadding(new Insets(8, 0, 8, 0));

        VBox layout = new VBox(10, form, buttons, new Label("Students:"), listView);
        return layout;
    }

    private void parseSkillsInto(Student student, String rawSkills) {
        if (rawSkills == null || rawSkills.isBlank()) return;
        for (String entry : rawSkills.split(";")) {
            String[] parts = entry.split(":");
            String name = parts[0].trim();
            SkillLevel level = parts.length > 1 ? SkillLevel.valueOf(parts[1].trim().toUpperCase()) : SkillLevel.BEGINNER;
            student.addSkill(new Skill(name, level));
        }
    }

    private void parsePreferencesInto(Student student, String rawPrefs) {
        if (rawPrefs == null || rawPrefs.isBlank()) return;
        for (String pref : rawPrefs.split(";")) {
            student.addPreference(pref.trim());
        }
    }

    private void refreshList(Iterable<Student> students) {
        displayList.clear();
        for (Student s : students) {
            displayList.add(s.displayInfo());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR, message);
        alert.showAndWait();
    }
}
