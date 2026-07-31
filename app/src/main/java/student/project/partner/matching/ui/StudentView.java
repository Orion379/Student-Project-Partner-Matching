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
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import student.project.partner.matching.exceptions.DuplicateStudentException;
import student.project.partner.matching.exceptions.StudentNotFoundException;
import student.project.partner.matching.model.Availability;
import student.project.partner.matching.model.Skill;
import student.project.partner.matching.model.SkillLevel;
import student.project.partner.matching.model.Student;
import student.project.partner.matching.service.CsvImporter;
import student.project.partner.matching.service.FileHandler;
import student.project.partner.matching.service.ImportResult;
import student.project.partner.matching.service.StudentManager;

/**
 * Handles registering, viewing, searching, updating, deleting, and sorting
 * students.
 */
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

    private final ObservableList<Skill> currentSkills = FXCollections.observableArrayList();
    private final ObservableList<String> currentPreferences = FXCollections.observableArrayList();

    private String selectedStudentId = null; // non-null while editing an existing student

    public StudentView(StudentManager studentManager) {
        this.studentManager = studentManager;
    }

    public BorderPane getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));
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

        // --- Skills builder ---
        ComboBox<String> skillNameBox = new ComboBox<>(FXCollections.observableArrayList(COMMON_SKILLS));
        skillNameBox.setEditable(true);
        skillNameBox.setPromptText("Choose or type a skill");

        ComboBox<SkillLevel> skillLevelBox = new ComboBox<>(FXCollections.observableArrayList(SkillLevel.values()));
        skillLevelBox.getSelectionModel().selectFirst();

        ListView<Skill> skillsListView = new ListView<>(currentSkills);
        skillsListView.setPrefHeight(80);

        Button addSkillButton = new Button("Add Skill");
        addSkillButton.getStyleClass().add("btn-primary");
        Button removeSkillButton = new Button("Remove Selected Skill");
        removeSkillButton.getStyleClass().add("btn-danger");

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
            if (selected != null)
                currentSkills.remove(selected);
        });

        // --- Preferences builder ---
        ComboBox<String> preferenceBox = new ComboBox<>(FXCollections.observableArrayList(COMMON_PREFERENCES));
        preferenceBox.setEditable(true);
        preferenceBox.setPromptText("Choose or type an interest");

        ListView<String> preferencesListView = new ListView<>(currentPreferences);
        preferencesListView.setPrefHeight(80);

        Button addPreferenceButton = new Button("Add Interest");
        addPreferenceButton.getStyleClass().add("btn-primary");
        Button removePreferenceButton = new Button("Remove Selected Interest");
        removePreferenceButton.getStyleClass().add("btn-danger");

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
            if (selected != null)
                currentPreferences.remove(selected);
        });

        GridPane form = new GridPane();
        form.getStyleClass().add("card");
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("ID (auto):"), idField);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Availability:"), availabilityBox);
        form.addRow(3, new Label("Skill:"), new HBox(6, skillNameBox, skillLevelBox, addSkillButton));
        form.addRow(4, new Label("Skills added:"), new HBox(6, skillsListView, removeSkillButton));
        form.addRow(5, new Label("Interest:"), new HBox(6, preferenceBox, addPreferenceButton));
        form.addRow(6, new Label("Interests added:"), new HBox(6, preferencesListView, removePreferenceButton));

        Button addButton = new Button("Add Student");
        addButton.getStyleClass().add("btn-primary");
        Button updateButton = new Button("Update Selected");
        updateButton.getStyleClass().add("btn-secondary");
        Button deleteButton = new Button("Delete Selected");
        deleteButton.getStyleClass().add("btn-danger");
        Button searchByNameButton = new Button("Search by Name");
        searchByNameButton.getStyleClass().add("btn-secondary");
        Button searchBySkillButton = new Button("Search by Skill");
        searchBySkillButton.getStyleClass().add("btn-secondary");
        Button refreshButton = new Button("Show All");
        refreshButton.getStyleClass().add("btn-secondary");
        Button sortByNameButton = new Button("Sort by Name");
        sortByNameButton.getStyleClass().add("btn-secondary");
        Button sortBySkillCountButton = new Button("Sort by Skill Count");
        sortBySkillCountButton.getStyleClass().add("btn-secondary");
        Button importCsvButton = new Button("Import CSV");
        importCsvButton.getStyleClass().add("btn-secondary");
        Button saveButton = new Button("Save to File");
        saveButton.getStyleClass().add("btn-secondary");
        Button loadButton = new Button("Load from File");
        loadButton.getStyleClass().add("btn-secondary");
        Button demoDataButton = new Button("Load Demo Data");
        demoDataButton.getStyleClass().add("btn-accent");

        addButton.setOnAction(e -> {
            try {
                Student s = new Student(idField.getText().trim(), nameField.getText().trim(),
                        availabilityBox.getValue());
                for (Skill sk : currentSkills)
                    s.addSkill(sk);
                for (String p : currentPreferences)
                    s.addPreference(p);
                studentManager.addStudent(s);
                refreshList(studentManager.getAllStudents());
                resetForm(idField, nameField);
            } catch (DuplicateStudentException ex) {
                showError(ex.getMessage());
            } catch (IllegalArgumentException ex) {
                showError("Invalid student details: " + ex.getMessage());
            }
        });

        // Clicking a row loads that student's data into the form for editing.
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null)
                return;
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
                studentManager.updateStudent(selectedStudentId, nameField.getText().trim(),
                        availabilityBox.getValue(), new ArrayList<>(currentSkills),
                        new ArrayList<>(currentPreferences));
                refreshList(studentManager.getAllStudents());
            } catch (StudentNotFoundException ex) {
                showError(ex.getMessage() + " (it may have been deleted.)");
            } catch (IllegalArgumentException ex) {
                showError("Invalid student details: " + ex.getMessage());
            }
        });

        deleteButton.setOnAction(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a student from the list first.");
                return;
            }
            try {
                studentManager.deleteStudent(extractId(selected));
                refreshList(studentManager.getAllStudents());
                resetForm(idField, nameField);
            } catch (StudentNotFoundException ex) {
                showError(ex.getMessage());
            }
        });

        searchByNameButton.setOnAction(e -> refreshList(studentManager.searchByName(nameField.getText().trim())));
        searchBySkillButton.setOnAction(e -> {
            String query = skillNameBox.getEditor().getText().trim();
            refreshList(studentManager.searchBySkill(query));
        });
        refreshButton.setOnAction(e -> refreshList(studentManager.getAllStudents()));
        sortByNameButton.setOnAction(e -> {
            studentManager.sortByName();
            refreshList(studentManager.getAllStudents());
        });
        sortBySkillCountButton.setOnAction(e -> {
            studentManager.sortBySkillCount();
            refreshList(studentManager.getAllStudents());
        });

        importCsvButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            var file = chooser.showOpenDialog(listView.getScene().getWindow());
            if (file == null)
                return;
            try {
                ImportResult result = new CsvImporter().importFromFile(file.getAbsolutePath());
                int added = 0;
                for (Student s : result.getStudents()) {
                    try {
                        studentManager.addStudent(s);
                        added++;
                    } catch (DuplicateStudentException ignored) {
                        // skip duplicates silently within the batch; reported in the summary below
                    }
                }
                refreshList(studentManager.getAllStudents());
                showInfo("Imported " + added + " students. Skipped " + result.getSkippedCount()
                        + " malformed row(s) from the file.");
            } catch (IOException ex) {
                showError("CSV import failed: " + ex.getMessage());
            }
        });

        saveButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setInitialFileName("students.txt");
            var file = chooser.showSaveDialog(listView.getScene().getWindow());
            if (file == null)
                return;
            try {
                fileHandler.saveStudents(studentManager.getAllStudents(), file.getAbsolutePath());
                showInfo("Saved " + studentManager.count() + " students to " + file.getName());
            } catch (IOException ex) {
                showError("Save failed: " + ex.getMessage());
            }
        });

        loadButton.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            var file = chooser.showOpenDialog(listView.getScene().getWindow());
            if (file == null)
                return;
            try {
                ImportResult result = fileHandler.loadStudents(file.getAbsolutePath());
                int added = 0;
                for (Student s : result.getStudents()) {
                    try {
                        studentManager.addStudent(s);
                        added++;
                    } catch (DuplicateStudentException ignored) {
                        // already registered - skip
                    }
                }
                refreshList(studentManager.getAllStudents());
                showInfo("Loaded " + added + " students. Skipped " + result.getSkippedCount()
                        + " unreadable row(s) from the file.");
            } catch (IOException ex) {
                showError("Load failed: " + ex.getMessage());
            }
        });

        demoDataButton.setOnAction(e -> {
            int added = 0;
            for (Student s : buildDemoStudents()) {
                try {
                    studentManager.addStudent(s);
                    added++;
                } catch (DuplicateStudentException ignored) {
                    // demo data already loaded - skip
                }
            }
            refreshList(studentManager.getAllStudents());
            showInfo("Loaded " + added + " demo students.");
        });

        HBox row1 = new HBox(8, addButton, updateButton, deleteButton);
        HBox row2 = new HBox(8, searchByNameButton, searchBySkillButton, refreshButton);
        HBox row3 = new HBox(8, sortByNameButton, sortBySkillCountButton);
        HBox row4 = new HBox(8, importCsvButton, saveButton, loadButton, demoDataButton);
        VBox buttonRows = new VBox(8, row1, row2, row3, row4);
        buttonRows.getStyleClass().add("card");

        // Collapsed by default: hidden AND not managed, so it takes up zero space
        // in the layout until the hamburger button is clicked.
        buttonRows.setVisible(false);
        buttonRows.setManaged(false);
        buttonRows.setOpacity(0);

        Button hamburgerButton = new Button("\u2630 Actions");
        hamburgerButton.getStyleClass().add("btn-hamburger");
        hamburgerButton.setOnAction(e -> toggleActionsDrawer(buttonRows, hamburgerButton));

        Label listLabel = new Label("Students (click a row to edit it)");
        listLabel.getStyleClass().add("section-title");

        VBox layout = new VBox(14, form, hamburgerButton, buttonRows, listLabel, listView);
        VBox.setVgrow(listView, Priority.ALWAYS);
        return layout;
    }

    /*
     * Shows or hides the actions drawer with a short fade, and flips the
     * hamburger label between the open (\u2630) and close (\u2715) glyphs.
     * Purely presentational - none of the button handlers inside the drawer change.
     */
    private void toggleActionsDrawer(VBox buttonRows, Button hamburgerButton) {
        boolean opening = !buttonRows.isVisible();
        if (opening) {
            buttonRows.setManaged(true);
            buttonRows.setVisible(true);
        }
        javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(160), buttonRows);
        fade.setToValue(opening ? 1 : 0);
        if (!opening) {
            fade.setOnFinished(ev -> {
                buttonRows.setVisible(false);
                buttonRows.setManaged(false);
            });
        }
        fade.play();
        hamburgerButton.setText(opening ? "\u2715 Close" : "\u2630 Actions");
    }

    /** ~10 hardcoded students so a demo never depends on typing data live. */
    private List<Student> buildDemoStudents() {
        List<Student> demo = new ArrayList<>();

        demo.add(makeDemo("Abel Girma", Availability.WEEKENDS,
                new Skill("Java", SkillLevel.ADVANCED), new Skill("SQL", SkillLevel.INTERMEDIATE),
                "Mobile App Development", "Cloud Computing"));
        demo.add(makeDemo("Bethlehem Alemu", Availability.WEEKDAYS_EVENING,
                new Skill("UI/UX Design", SkillLevel.ADVANCED), new Skill("HTML", SkillLevel.INTERMEDIATE),
                "Web Development", "Mobile App Development"));
        demo.add(makeDemo("Dawit Bekele", Availability.FLEXIBLE_ANYTIME,
                new Skill("Python", SkillLevel.INTERMEDIATE), new Skill("Data Analysis", SkillLevel.ADVANCED),
                "Data Science", "Artificial Intelligence"));
        demo.add(makeDemo("Eyerusalem Tadesse", Availability.WEEKDAYS_MORNING,
                new Skill("Technical Writing", SkillLevel.ADVANCED),
                new Skill("Public Speaking", SkillLevel.INTERMEDIATE),
                "Cybersecurity", "Web Development"));
        demo.add(makeDemo("Fikru Wondimu", Availability.WEEKENDS,
                new Skill("JavaScript", SkillLevel.ADVANCED), new Skill("CSS", SkillLevel.ADVANCED),
                "Web Development", "Game Development"));
        demo.add(makeDemo("Genet Mulugeta", Availability.WEEKDAYS_AFTERNOON,
                new Skill("Project Management", SkillLevel.ADVANCED), new Skill("Public Speaking", SkillLevel.ADVANCED),
                "Cloud Computing", "IoT"));
        demo.add(makeDemo("Henok Assefa", Availability.FLEXIBLE_ANYTIME,
                new Skill("Graphic Design", SkillLevel.INTERMEDIATE), new Skill("Video Editing", SkillLevel.ADVANCED),
                "Game Development", "Web Development"));
        demo.add(makeDemo("Kalkidan Yohannes", Availability.WEEKDAYS_EVENING,
                new Skill("Java", SkillLevel.BEGINNER), new Skill("Data Analysis", SkillLevel.INTERMEDIATE),
                "Artificial Intelligence", "Data Science"));
        demo.add(makeDemo("Lidiya Solomon", Availability.WEEKENDS,
                new Skill("CSS", SkillLevel.BEGINNER), new Skill("UI/UX Design", SkillLevel.INTERMEDIATE),
                "Mobile App Development", "Blockchain"));
        demo.add(makeDemo("Mikias Tesfaye", Availability.WEEKDAYS_MORNING,
                new Skill("Python", SkillLevel.ADVANCED), new Skill("Technical Writing", SkillLevel.BEGINNER),
                "Cybersecurity", "IoT"));

        return demo;
    }

    private Student makeDemo(String name, Availability availability, Skill skill1, Skill skill2,
            String pref1, String pref2) {
        Student s = new Student(studentManager.generateNextId(), name, availability);
        s.addSkill(skill1);
        s.addSkill(skill2);
        s.addPreference(pref1);
        s.addPreference(pref2);
        return s;
    }

    private String extractId(String displayLine) {
        return displayLine.split("]")[0].replace("[", "").trim();
    }

    // Clears the form and prepares a fresh auto-generated ID for the next new
    // student.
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
