
import javafx.scene.control.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

public class StudentTaskManager extends Application {

    private final ObservableList<StudentTask> tasks = FXCollections.observableArrayList();

    private ListView<StudentTask> taskList;
    private TextField taskInput;
    private DatePicker deadlinePicker;
    private Label saveStatus;
    private Label backgroundStatus;
    private Label heading;

    private VBox root;
    private Button accessibilityButton;
    private boolean accessibleMode = false;
    private Thread backgroundThread;

    @Override
    public void start(Stage stage) {

        heading = new Label("Student Task Manager");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        taskInput = new TextField();
        taskInput.setPromptText("Enter task name");

        deadlinePicker = new DatePicker();
        deadlinePicker.setPromptText("Select deadline");

        Button addButton = new Button("Add Task");
        Button completeButton = new Button("Mark Completed");

        accessibilityButton = new Button("Enable Accessible Mode");

        addButton.setTooltip(new Tooltip("Add a task with its deadline."));
        completeButton.setTooltip(
                new Tooltip("Mark the selected task as completed."));
        accessibilityButton.setTooltip(
                new Tooltip("Switch to high-contrast colors and larger text."));

        taskInput.setTooltip(new Tooltip("Type the assignment or exam name."));
        deadlinePicker.setTooltip(new Tooltip("Choose the task deadline."));

        taskList = new ListView<>(tasks);
        taskList.setPrefHeight(300);

        taskList.setCellFactory(list -> new ListCell<StudentTask>() {
            @Override
            protected void updateItem(StudentTask task, boolean empty) {
                super.updateItem(task, empty);

                if (empty || task == null) {
                    setText(null);
                } else {
                    setText(task.toString());
                }
            }
        });

        saveStatus = new Label("Tasks have not been saved yet.");
        backgroundStatus = new Label("Background activity is starting...");

        HBox inputRow = new HBox(10, taskInput, deadlinePicker);
        HBox buttonRow = new HBox(10, addButton, completeButton,
                accessibilityButton);

        VBox content = new VBox(12, heading, inputRow, buttonRow,
                new Label("My Tasks"), taskList,
                saveStatus, backgroundStatus);

        content.setPadding(new Insets(20));

        root = new VBox(content);
        root.setPadding(new Insets(10));

        applyTheme();

        BorderPane mainLayout = new BorderPane();
        mainLayout.setCenter(root);

        addButton.setOnAction(event -> addTask());
        completeButton.setOnAction(event -> completeTask());

        accessibilityButton.setOnAction(event -> {
            accessibleMode = !accessibleMode;
            applyTheme();

            accessibilityButton.setText(accessibleMode
                    ? "Disable Accessible Mode"
                    : "Enable Accessible Mode");
        });

        Scene scene = new Scene(mainLayout, 800, 550);

        stage.setTitle("Student Task Manager");
        stage.setScene(scene);
        stage.show();

        startBackgroundActivity();
    }

    private void addTask() {

        String name = taskInput.getText().trim();
        LocalDate deadline = deadlinePicker.getValue();

        if (name.isEmpty() || deadline == null) {
            showAlert("Missing Information",
                    "Please enter a task name and select a deadline.");
            return;
        }

        tasks.add(new StudentTask(name, deadline, false));

        taskInput.clear();
        deadlinePicker.setValue(null);

        saveTasks();
    }

    private void completeTask() {

        StudentTask selected = taskList.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            showAlert("No Task Selected",
                    "Please select a task before marking it complete.");
            return;
        }

        selected.setCompleted(true);
        taskList.refresh();

        saveTasks();
    }

    private void saveTasks() {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get("tasks.csv"),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            writer.write("Task Name, Deadline, Status");
            writer.newLine();

            for (StudentTask task : tasks) {
                writer.write(csvEscape(task.getName()) + ","
                        + task.getDeadline() + ","
                        + (task.isCompleted()
                        ? "Completed" : "Pending"));
                writer.newLine();
            }

            saveStatus.setText("Saved successfully: "
                    + new File("tasks.csv").getAbsolutePath());

        } catch (IOException exception) {
            saveStatus.setText("File saving failed: "
                    + exception.getMessage());
        }
    }

    private String csvEscape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void startBackgroundActivity() {

        backgroundThread = new Thread(() -> {

            String[] messages = {
                    "Loading saved tasks...",
                    "Checking upcoming deadlines...",
                    "Background activity is running..."
            };

            int index = 0;

            while (!Thread.currentThread().isInterrupted()) {

                final String message = messages[index];

                Platform.runLater(() ->
                        backgroundStatus.setText(message));

                index = (index + 1) % messages.length;

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        backgroundThread.setDaemon(true);
        backgroundThread.start();
    }

    private void applyTheme() {

        if (accessibleMode) {

            root.setStyle(
                    "-fx-background-color: #000000; -fx-font-size: 18px;");

            heading.setStyle(
                    "-fx-text-fill: #FFFF00; "
                    + "-fx-font-size: 28px; -fx-font-weight: bold;");

            saveStatus.setStyle("-fx-text-fill: #FFFFFF;");
            backgroundStatus.setStyle("-fx-text-fill: #FFFFFF;");

            taskInput.setStyle(
                    "-fx-background-color: white; "
                    + "-fx-text-fill: black; -fx-font-size: 18px;");

            deadlinePicker.setStyle("-fx-font-size: 18px;");

            taskList.setStyle(
                    "-fx-control-inner-background: white; "
                    + "-fx-font-size: 18px;");

            accessibilityButton.setStyle(
                    "-fx-background-color: #FFFF00; "
                    + "-fx-text-fill: black; -fx-font-size: 18px;");

        } else {

            root.setStyle(
                    "-fx-background-color: #F2F5F9; -fx-font-size: 14px;");

            heading.setStyle(
                    "-fx-text-fill: #17365D; "
                    + "-fx-font-size: 24px; -fx-font-weight: bold;");

            saveStatus.setStyle("-fx-text-fill: #176B36;");
            backgroundStatus.setStyle("-fx-text-fill: #17365D;");

            taskInput.setStyle("-fx-font-size: 14px;");
            deadlinePicker.setStyle("-fx-font-size: 14px;");
            taskList.setStyle("-fx-font-size: 14px;");

            accessibilityButton.setStyle(
                    "-fx-background-color: #DCE6F1; "
                    + "-fx-text-fill: #17365D;");
        }
    }

    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {

        if (backgroundThread != null) {
            backgroundThread.interrupt();
        }
    }

    private static class StudentTask {

        private final String name;
        private final LocalDate deadline;
        private boolean completed;

        public StudentTask(String name, LocalDate deadline,
                           boolean completed) {
            this.name = name;
            this.deadline = deadline;
            this.completed = completed;
        }

        public String getName() {
            return name;
        }

        public LocalDate getDeadline() {
            return deadline;
        }

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }

        @Override
        public String toString() {
            return name + " | Deadline: " + deadline
                    + " | Status: "
                    + (completed ? "Completed" : "Pending");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}