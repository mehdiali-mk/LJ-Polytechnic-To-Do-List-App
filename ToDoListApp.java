import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Represents a single task in the To-Do list.
 * This class is serializable to allow for saving and loading tasks to/from a
 * file.
 */
class Task implements Serializable {
    private static final long serialVersionUID = 1L; // Ensures version compatibility during serialization
    private String description;
    private Date dueDate;
    private boolean isCompleted;

    public Task(String description, Date dueDate) {
        this.description = description;
        this.dueDate = dueDate;
        this.isCompleted = false;
    }

    // Getters and Setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    /**
     * Provides a string representation of the task for display in the JList.
     * It includes the description and the formatted due date.
     */
    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String status = isCompleted ? "[COMPLETED] " : "";
        return status + description + " (Due: " + sdf.format(dueDate) + ")";
    }
}

/**
 * The main class for the To-Do List Application.
 * It sets up the GUI and handles all the application logic.
 */
public class ToDoListApp extends JFrame {

    // --- GUI Components ---
    private DefaultListModel<Task> taskListModel;
    private JList<Task> taskList;
    private JTextField taskInputField;
    private JTextField dateInputField;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton completeButton;

    // --- Data Storage ---
    private static final String DATA_FILE = "tasks.ser"; // File to store tasks

    public ToDoListApp() {
        // --- Frame Setup ---
        setTitle("To-Do List Application");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // --- Main Panel ---
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(mainPanel);

        // --- Task List Display ---
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(taskList);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.add(new JLabel("Task:"));
        inputPanel.add(new JLabel("Due Date (yyyy-MM-dd):"));
        taskInputField = new JTextField();
        dateInputField = new JTextField();
        inputPanel.add(taskInputField);
        inputPanel.add(dateInputField);
        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        addButton = new JButton("Add Task");
        updateButton = new JButton("Update Task");
        deleteButton = new JButton("Delete Task");
        completeButton = new JButton("Mark as Complete");
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(completeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // --- Load existing tasks ---
        loadTasks();

        // --- Setup Action Listeners for Buttons ---
        setupActionListeners();

        // --- Setup Reminder System ---
        setupReminders();
    }

    /**
     * Configures the event handlers (ActionListeners) for all the buttons.
     */
    private void setupActionListeners() {
        // Add Task Button
        addButton.addActionListener(e -> addTask());

        // Update Task Button
        updateButton.addActionListener(e -> updateTask());

        // Delete Task Button
        deleteButton.addActionListener(e -> deleteTask());

        // Mark as Complete Button
        completeButton.addActionListener(e -> markTaskAsComplete());

        // Add a listener to the list to populate input fields when a task is selected
        taskList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Task selectedTask = taskList.getSelectedValue();
                if (selectedTask != null) {
                    taskInputField.setText(selectedTask.getDescription());
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    dateInputField.setText(sdf.format(selectedTask.getDueDate()));
                }
            }
        });
    }

    /**
     * Adds a new task to the list based on user input.
     */
    private void addTask() {
        String description = taskInputField.getText().trim();
        String dateStr = dateInputField.getText().trim();

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task description cannot be empty.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dueDate = sdf.parse(dateStr);
            Task newTask = new Task(description, dueDate);
            taskListModel.addElement(newTask);
            clearInputFields();
            saveTasks();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use yyyy-MM-dd.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Updates the selected task with new information from the input fields.
     */
    private void updateTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to update.", "Selection Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String description = taskInputField.getText().trim();
        String dateStr = dateInputField.getText().trim();

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task description cannot be empty.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dueDate = sdf.parse(dateStr);
            Task selectedTask = taskListModel.getElementAt(selectedIndex);
            selectedTask.setDescription(description);
            selectedTask.setDueDate(dueDate);
            taskList.repaint(); // Repaint the list to show the updated task
            clearInputFields();
            saveTasks();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use yyyy-MM-dd.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Deletes the selected task from the list.
     */
    private void deleteTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex != -1) {
            taskListModel.remove(selectedIndex);
            clearInputFields();
            saveTasks();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task to delete.", "Selection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Marks the selected task as completed.
     */
    private void markTaskAsComplete() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex != -1) {
            Task task = taskListModel.getElementAt(selectedIndex);
            task.setCompleted(true);
            taskList.repaint(); // Refresh the list to show the [COMPLETED] status
            saveTasks();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task to mark as complete.", "Selection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Clears the input fields after an operation.
     */
    private void clearInputFields() {
        taskInputField.setText("");
        dateInputField.setText("");
        taskList.clearSelection();
    }

    /**
     * Saves the current list of tasks to a file using serialization.
     */
    private void saveTasks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            ArrayList<Task> tasks = new ArrayList<>();
            for (int i = 0; i < taskListModel.size(); i++) {
                tasks.add(taskListModel.getElementAt(i));
            }
            oos.writeObject(tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving tasks: " + e.getMessage(), "File Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads tasks from the file into the application.
     */
    @SuppressWarnings("unchecked")
    private void loadTasks() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
                ArrayList<Task> tasks = (ArrayList<Task>) ois.readObject();
                for (Task task : tasks) {
                    taskListModel.addElement(task);
                }
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(this, "Error loading tasks: " + e.getMessage(), "File Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Sets up a timer to check for task reminders periodically.
     */
    private void setupReminders() {
        Timer timer = new Timer(true); // Run timer as a daemon thread
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Date now = new Date();
                for (int i = 0; i < taskListModel.size(); i++) {
                    Task task = taskListModel.getElementAt(i);
                    if (!task.isCompleted()) {
                        long diff = task.getDueDate().getTime() - now.getTime();
                        long diffMinutes = diff / (60 * 1000);
                        // Remind if the task is due within the next 30 minutes
                        if (diffMinutes > 0 && diffMinutes <= 30) {
                            // Use SwingUtilities.invokeLater to ensure thread safety with Swing components
                            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(ToDoListApp.this,
                                    "Reminder: Task '" + task.getDescription() + "' is due soon!",
                                    "Task Reminder",
                                    JOptionPane.INFORMATION_MESSAGE));
                        }
                    }
                }
            }
        }, 0, 60 * 1000); // Check every 60 seconds
    }

    /**
     * The main entry point of the application.
     */
    public static void main(String[] args) {
        // Run the GUI on the Event Dispatch Thread (EDT) for thread safety
        SwingUtilities.invokeLater(() -> {
            new ToDoListApp().setVisible(true);
        });
    }
}
