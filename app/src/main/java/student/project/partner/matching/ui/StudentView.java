package student.project.partner.matching.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import student.project.partner.matching.model.Availability;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;
import student.project.partner.matching.service.CsvImporter;
import student.project.partner.matching.service.FileHandler;
import student.project.partner.matching.service.StudentManager;

/** Handles registering, viewing, searching, updating, and deleting students. */
public class StudentView {

    // Preset options shown in the dropdowns. Both ComboBoxes are still
    // editable, so a student can type something not on the list if needed.
    private static final String[] COMMON_SKILLS = {
            "Java", "Python", "JavaScript", "HTML", "CSS", "UI/UX Design",
            "Data Analysis", "Public Speaking", "Technical Writing",
            "Project Management", "Video Editing", "Graphic Design"
    };
    private static final String[] COMMON_PREFERENCES = {
            "Mobile App Development", "Web Development", "Artificial Intelligence",
            "Data Science", "Game Development", "Cybersecurity",
            "Cloud Computing", "IoT", "Blockchain"
    };

    private final StudentManager studentManager;
    private final FileHandler fileHandler = new FileHandler();
    private final ObservableList<String> displayList = FXCollections.observableArrayList();
    private final ListView<String> listView = new ListView<>(displayList);

    // The skills/preferences currently being built up in the form, before Add/Update is clicked.
    private final ObservableList<Skill> currentSkills = FXCollections.observableArrayList();
    private final ObservableList<String> currentPreferences = FXCollections.observableArrayList();

    private String selectedStudentId = null; // non-null while editing an existing student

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
        TextField idField = new TextField(studentManager.generateNextId());
        idField.setEditable(false); // auto-generated, not typed by the user

        TextField nameField = new TextField();

        ComboBox<Availability> availabilityBox = new ComboBox<>(
                FXCollections.observableArrayList(Availability.values()));
        availabilityBox.getSelectionModel().selectFirst();

        // --- Skills builder: pick a skill + level, click Add, it appears in the list below ---
        ComboBox<String> skillNameBox = new ComboBox<>(FXCollections.observableArrayList(COMMON_SKILLS));
        skillNameBox.setEditable(true);
        skillNameBox.setPromptText("Choose or type a skill");

        ComboBox<SkillLevel> skillLevelBox = new ComboBox<>(FXCollections.observableArrayList(SkillLevel.values()));
        skillLevelBox.getSelectionModel().selectFirst();

        ListView<Skill> skillsListView = new ListView<>(currentSkills);
        skillsListView.setPrefHeight(80);

        Button addSkillButton = new Button("Add Skill");
        Button removeSkillButton = new Button("Remove Selected Skill");

        addSkillButton.setOnAction(e -> {
            String name = skillNameBox.getValue();
            if (name == null || name.isBlank()) {
                showError("Choose or type a skill name first.");
                return;
            }
            currentSkills.add(new Skill(name.trim(), skillLevelBox.getValue()));
            skillNameBox.getEditor().clear();
            skillNameBox.setValue(null);
        });
        removeSkillButton.setOnAction(e -> {
            Skill selected = skillsListView.getSelectionModel().getSelectedItem();
            if (selected != null) currentSkills.remove(selected);
        });

        // --- Preferences builder: same add/remove pattern ---
        ComboBox<String> preferenceBox = new ComboBox<>(FXCollections.observableArrayList(COMMON_PREFERENCES));
        preferenceBox.setEditable(true);
        preferenceBox.setPromptText("Choose or type an interest");

        ListView<String> preferencesListView = new ListView<>(currentPreferences);
        preferencesListView.setPrefHeight(80);

        Button addPreferenceButton = new Button("Add Interest");
        Button removePreferenceButton = new Button("Remove Selected Interest");

        addPreferenceButton.setOnAction(e -> {
            String pref = preferenceBox.getValue();
            if (pref == null || pref.isBlank()) {
                showError("Choose or type an interest first.");
                return;
            }
            currentPreferences.add(pref.trim());
            preferenceBox.getEditor().clear();
            preferenceBox.setValue(null);
        });
        removePreferenceButton.setOnAction(e -> {
            String selected = preferencesListView.getSelectionModel().getSelectedItem();
            if (selected != null) currentPreferences.remove(selected);
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("ID (auto):"), idField);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Availability:"), availabilityBox);
        form.addRow(3, new Label("Skill:"), new HBox(6, skillNameBox, skillLevelBox, addSkillButton));
        form.addRow(4, new Label("Skills added:"), new HBox(6, skillsListView, removeSkillButton));
        form.addRow(5, new Label("Interest:"), new HBox(6, preferenceBox, addPreferenceButton));
        form.addRow(6, new Label("Interests added:"), new HBox(6, preferencesListView, removePreferenceButton));

        Button addButton = new Button("Add Student");
        Button updateButton = new Button("Update Selected");
        Button deleteButton = new Button("Delete Selected");
        Button searchByNameButton = new Button("Search by Name");
        Button searchBySkillButton = new Button("Search by Skill");
        Button refreshButton = new Button("Show All");
        Button importCsvButton = new Button("Import CSV");
        Button saveButton = new Button("Save to File");
        Button loadButton = new Button("Load from File");

        addButton.setOnAction(e -> {
            try {
                Student s = new Student(idField.getText().trim(), nameField.getText().trim(),
                        availabilityBox.getValue());
                for (Skill sk : currentSkills) s.addSkill(sk);
                for (String p : currentPreferences) s.addPreference(p);
                studentManager.addStudent(s);
                refreshList(studentManager.getAllStudents());
                resetForm(idField, nameField);
            } catch (Exception ex) {
                showError("Could not add student: " + ex.getMessage());
            }
        });

        // Clicking a row loads that student's data into the form for editing.
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) return;
            String id = extractId(newVal);
            studentManager.findById(id).ifPresent(s -> {
                selectedStudentId = s.getId();
                idField.setText(s.getId());
                nameField.setText(s.getName());
                availabilityBox.setValue(s.getAvailability());
                currentSkills.setAll(s.getSkills());
                currentPreferences.setAll(s.getPreferences());
            });
        });

        updateButton.setOnAction(e -> {
            if (selectedStudentId == null) {
                showError("Select a student from the list first, edit the fields, then click Update.");
                return;
            }
            try {
                boolean updated = studentManager.updateStudent(selectedStudentId, nameField.getText().trim(),
                        availabilityBox.getValue(), new ArrayList<>(currentSkills), new ArrayList<>(currentPreferences));
                if (!updated) {
                    showError("That student no longer exists (was it deleted?).");
                } else {
                    refreshList(studentManager.getAllStudents());
                }
            } catch (Exception ex) {
                showError("Could not update student: " + ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a student from the list first.");
                return;
            }
            studentManager.deleteStudent(extractId(selected));
            refreshList(studentManager.getAllStudents());
            resetForm(idField, nameField);
        });

        searchByNameButton.setOnAction(e -> refreshList(studentManager.searchByName(nameField.getText().trim())));
        searchBySkillButton.setOnAction(e -> {
            String query = skillNameBox.getEditor().getText().trim();
            refreshList(studentManager.searchBySkill(query));
        });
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

        saveButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setInitialFileName("students.txt");
            var file = chooser.showSaveDialog(listView.getScene().getWindow());
            if (file != null) {
                try {
                    fileHandler.saveStudents(studentManager.getAllStudents(), file.getAbsolutePath());
                    showInfo("Saved " + studentManager.count() + " students to " + file.getName());
                } catch (IOException ex) {
                    showError("Save failed: " + ex.getMessage());
                }
            }
        });

        loadButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            var file = chooser.showOpenDialog(listView.getScene().getWindow());
            if (file != null) {
                try {
                    for (Student s : fileHandler.loadStudents(file.getAbsolutePath())) {
                        studentManager.addStudent(s);
                    }
                    refreshList(studentManager.getAllStudents());
                } catch (IOException ex) {
                    showError("Load failed: " + ex.getMessage());
                }
            }
        });

        HBox row1 = new HBox(8, addButton, updateButton, deleteButton);
        HBox row2 = new HBox(8, searchByNameButton, searchBySkillButton, refreshButton);
        HBox row3 = new HBox(8, importCsvButton, saveButton, loadButton);
        VBox buttonRows = new VBox(6, row1, row2, row3);
        buttonRows.setPadding(new Insets(8, 0, 8, 0));

        VBox layout = new VBox(10, form, buttonRows,
                new Label("Students (click a row to edit it):"), listView);
        return layout;
    }

    private String extractId(String displayLine) {
        return displayLine.split("]")[0].replace("[", "").trim();
    }

    /** Clears the form and prepares a fresh auto-generated ID for the next new student. */
    private void resetForm(TextField idField, TextField nameField) {
        idField.setText(studentManager.generateNextId());
        nameField.clear();
        currentSkills.clear();
        currentPreferences.clear();
        selectedStudentId = null;
    }

    private void refreshList(Iterable<Student> students) {
        displayList.clear();
        for (Student s : students) {
            displayList.add(s.displayInfo());
        }
    }

    private void showError(String message) {
        new Alert(AlertType.ERROR, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(AlertType.INFORMATION, message).showAndWait();
    }
}
