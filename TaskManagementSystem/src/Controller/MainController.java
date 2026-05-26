package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Task;
import Util.FileHandler;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javafx.scene.layout.BorderPane;

public class MainController {

    @FXML
    private ListView<Task> listView;

    @FXML
    private TextField titleField;

    @FXML
    private ComboBox<String> statusBox;

    @FXML
    private TextField addedByField;

    @FXML
    private TextField userField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Label totalLabel;

    @FXML
    private ComboBox<String> userBox;
    
    @FXML
    private BorderPane rootPane;
    
    private ObservableList<Task> tasks = FXCollections.observableArrayList();
    private ObservableList<Task> allTasks = FXCollections.observableArrayList();
    private int idCounter = 1;
    private Set<String> users = new HashSet<>();
    
    private String currentFont = "System";
    private int currentSize = 14;
    private boolean isBold = false;
    
    private static final String DATA_FILE = "Tasks.csv";

    @FXML
    public void initialize() {
        try {
            statusBox.getItems().addAll("open", "closed");
            
            loadTasksFromFile();
            
            updateUserBox();
            
            listView.setCellFactory(param -> new ListCell<Task>() {
                @Override
                protected void updateItem(Task item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(String.format("[%d] %s - %s - by: %s - %s", 
                                item.getId(), item.getTitle(), item.getStatus(), 
                                item.getAddedBy(), item.getDate()));
                    }
                }
            });
            
            updateTotal();
            
        } catch (Exception e) {
            showAlert("Error initializing application: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadTasksFromFile() {
        try {
            List<Task> loaded = FileHandler.loadTasks(DATA_FILE);
            allTasks.clear();
            tasks.clear();
            allTasks.addAll(loaded);
            tasks.addAll(loaded);
            listView.setItems(tasks);
            
            if (!allTasks.isEmpty()) {
                idCounter = allTasks.stream()
                        .mapToInt(Task::getId)
                        .max()
                        .orElse(0) + 1;
            }
            
            users.clear();
            for (Task t : allTasks) {
                users.add(t.getAddedBy());
            }
            
        } catch (Exception e) {
            showAlert("Failed to load tasks: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void saveTasksToFile() {
        try {
            FileHandler.saveTasks(DATA_FILE, new ArrayList<>(allTasks));
        } catch (Exception e) {
            showAlert("Failed to save tasks: " + e.getMessage());
        }
    }
    
    private void updateUserBox() {
        userBox.getItems().clear();
        userBox.getItems().addAll(users);
    }
    
    // Req 1 ..
    @FXML
    private void addTask() {
        if (!validateInput()) {
            return;
        }
        
        Task task = new Task(
                idCounter++,
                titleField.getText().trim(),
                statusBox.getValue(),
                addedByField.getText().trim(),
                datePicker.getValue()
        );
        
        allTasks.add(task);
        tasks.add(task);
        
        String addedBy = addedByField.getText().trim();
        if (!users.contains(addedBy)) {
            users.add(addedBy);
            updateUserBox();
        }
        
        saveTasksToFile();
        
        updateTotal();
        clearFields();
        showAlert("Task added successfully!");
    }
    
    // Req. 2 ..
    private boolean validateInput() {
        if (titleField.getText() == null || titleField.getText().trim().isEmpty()) {
            showAlert("Error: Title is required");
            return false;
        }
        
        if (statusBox.getValue() == null || statusBox.getValue().isEmpty()) {
            showAlert("Error: Status must be either 'open' or 'closed'");
            return false;
        }
        
        if (!statusBox.getValue().equalsIgnoreCase("open") && 
            !statusBox.getValue().equalsIgnoreCase("closed")) {
            showAlert("Error: Status must be 'open' or 'closed'");
            return false;
        }
        
        if (addedByField.getText() == null || addedByField.getText().trim().isEmpty()) {
            showAlert("Error: 'Added By' field is required");
            return false;
        }
        
        if (datePicker.getValue() == null) {
            showAlert("Error: Please select a valid date");
            return false;
        }
        
        return true;
    }
    
    // Req. 6 ..
    @FXML
    private void showUserTasks() {
        String user = userField.getText();
        
        if (user == null || user.trim().isEmpty()) {
            showAlert("Please enter a username");
            return;
        }
        
        List<Task> filtered = allTasks.stream()
                .filter(t -> t.getAddedBy().equalsIgnoreCase(user.trim()))
                .sorted(Comparator.comparingInt(Task::getId))
                .collect(Collectors.toList());
        
        if (filtered.isEmpty()) {
            showAlert("No tasks found for user: " + user);
            tasks.clear();
            listView.setItems(tasks);
        } else {
            tasks.setAll(filtered);
            showAlert("Found " + filtered.size() + " task(s) for user: " + user);
        }
        
        updateTotal();
    }
    
    //  Req. 7 ..
    @FXML
    private void showFirst4() {
        List<Task> result = allTasks.stream()
                .sorted(Comparator.comparing(Task::getDate))
                .limit(4)
                .collect(Collectors.toList());
        
        tasks.setAll(result);
        
        if (result.isEmpty()) {
            showAlert("No tasks found");
        } else {
            showAlert("Showing earliest " + result.size() + " task(s)");
        }
        
        updateTotal();
    }
    
    //  Req. 8 ..
    @FXML
    private void showSpecial() {
        List<Task> result = allTasks.stream()
                .filter(t -> {
                    String title = t.getTitle().toLowerCase();
                    return title.startsWith("a") && title.length() == 7;
                })
                .collect(Collectors.toList());
        
        tasks.setAll(result);
        
        if (result.isEmpty()) {
            showAlert("No tasks found with title starting with 'a' and exactly 7 letters");
        } else {
            showAlert("Found " + result.size() + " special task(s)");
        }
        
        updateTotal();
    }
    
    // Req 10 ..
    @FXML
    private void countStatus() {
        long open = allTasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("open"))
                .count();
        
        long closed = allTasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("closed"))
                .count();
        
        showAlert("Task Status Summary:\n" +
                  "Open Tasks: " + open + "\n" +
                  "Closed Tasks: " + closed);
    }
    
    //  Req. 9 ..
    @FXML
    private void maxUser() {
        if (allTasks.isEmpty()) {
            showAlert("No tasks available to analyze");
            return;
        }
        
        Map<String, Long> taskCountByUser = allTasks.stream()
                .collect(Collectors.groupingBy(Task::getAddedBy, Collectors.counting()));
        
        String mostActiveUser = Collections.max(taskCountByUser.entrySet(), 
                Map.Entry.comparingByValue()).getKey();
        
        long maxTasks = taskCountByUser.get(mostActiveUser);
        
        showAlert("Most Active User: " + mostActiveUser + "\n" +
                  "Total Tasks Added: " + maxTasks);
    }
    
    //  Req. 11 ..
    @FXML
    private void countUserTasks() {
        String selectedUser = userBox.getValue();
        
        if (selectedUser == null || selectedUser.isEmpty()) {
            showAlert("Please select a user from the dropdown");
            return;
        }
        
        long count = allTasks.stream()
                .filter(t -> t.getAddedBy().equalsIgnoreCase(selectedUser))
                .count();
        
        showAlert("User: " + selectedUser + "\n" +
                  "Total Tasks: " + count);
    }
    
    
    @FXML
    private void showAllTasks() {
        tasks.setAll(allTasks);
        updateTotal();
        showAlert("Showing all " + allTasks.size() + " tasks");
    }
    
    // Req. 5 ..
    private void updateTotal() {
        totalLabel.setText("Total Tasks: " + tasks.size() + " / " + allTasks.size());
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Task Management System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void clearFields() {
        titleField.clear();
        addedByField.clear();
        statusBox.setValue(null);
        datePicker.setValue(null);
        titleField.requestFocus();
    }
    
    //  Req. 12 ..
    
    // Exit application
    @FXML
    private void exitApp() {
        saveTasksToFile();
        System.exit(0);
    }
    
    // Font Family
    @FXML
    private void setFontArial() {
        currentFont = "Arial";
        applyFont();
    }
    
    @FXML
    private void setFontTimes() {
        currentFont = "Times New Roman";
        applyFont();
    }
    
    // Font Size
    @FXML
    private void setSize12() {
        currentSize = 12;
        applyFont();
    }
    
    @FXML
    private void setSize16() {
        currentSize = 16;
        applyFont();
    }
    
    @FXML
    private void setSize20() {
        currentSize = 20;
        applyFont();
    }
    
    // Font Style
    @FXML
    private void setBold() {
        isBold = true;
        applyFont();
    }
    
    @FXML
    private void setNormal() {
        isBold = false;
        applyFont();
    }
    
    private void applyFont() {
        String style = String.format(
            "-fx-font-family: '%s'; -fx-font-size: %dpx; %s",
            currentFont,
            currentSize,
            isBold ? "-fx-font-weight: bold;" : "-fx-font-weight: normal;"
        );
        rootPane.setStyle(style);
    }
    
    // Req. 12 ..
    @FXML
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Task Management System");
        alert.setHeaderText("Task Management System v1.0");
        alert.setContentText(
            "CSCI 2108 - Programming III Lab\n" +
            "The Islamic University of Gaza\n\n" +
            "Features:\n" +
            "Add and manage tasks\n" +
            "Filter tasks by user\n" +
            "Find earliest 4 tasks\n" +
            "Find special tasks (starts with 'a', 7 letters)\n" +
            "Count open/closed tasks\n" +
            "Identify most active user\n" +
            "Count tasks per user\n" +
            "Customizable appearance\n\n" +
            "Developed by: Marah Ziyad"
        );
        alert.showAndWait();
    }
}
