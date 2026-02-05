import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private List<Task> tasks;
    private static final String FILE_PATH = "data/tasks.txt";

    public TaskManager() {
        this.tasks = new ArrayList<>();
        loadTasks();
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void addTask(String description, String priority) {
        Task newTask = new Task(description, priority);
        tasks.add(newTask);
        System.out.println("Task added successfully!");
        saveTasks();
    }

    public void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
        } else {
            System.out.println("\n--- Task List ---");
            for (int i = 0; i < tasks.size(); i++) {
                System.out.println((i + 1) + ". " + tasks.get(i));
            }
            System.out.println("-----------------");
        }
    }

    public void markTaskComplete(int index) {
        if (isValidIndex(index)) {
            tasks.get(index).setComplete(true);
            System.out.println("Task marked as complete!");
            saveTasks();
        } else {
            System.out.println("Invalid task number.");
        }
    }

    public void deleteTask(int index) {
        if (isValidIndex(index)) {
            Task removed = tasks.remove(index);
            System.out.println("Task deleted: " + removed.getDescription());
            saveTasks();
        } else {
            System.out.println("Invalid task number.");
        }
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < tasks.size();
    }

    private void saveTasks() {
        File file = new File(FILE_PATH);
        System.out.println("DEBUG: Saving to " + file.getAbsolutePath());
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Task task : tasks) {
                writer.write(task.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
            // Attempt to create directory if it doesn't exist
            File parentDir = file.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
                    for (Task task : tasks) {
                        writer.write(task.toFileString());
                        writer.newLine();
                    }
                } catch (IOException retryEx) {
                    System.out.println("Retry saving failed: " + retryEx.getMessage());
                }
            }
        }
    }

    private void loadTasks() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Task task = Task.fromFileString(line);
                if (task != null) {
                    tasks.add(task);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
    }
}
