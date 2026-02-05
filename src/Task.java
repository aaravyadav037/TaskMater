import java.io.Serializable;

public class Task implements Serializable {
    private String description;
    private String priority;
    private boolean isComplete;

    public Task(String description, String priority) {
        this.description = description;
        this.priority = priority;
        this.isComplete = false;
    }

    // Getters and Setters
    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public void setComplete(boolean complete) {
        isComplete = complete;
    }

    // Convert to String for file storage (Format: description|priority|isComplete)
    public String toFileString() {
        return description + "|" + priority + "|" + isComplete;
    }

    // Create Task from String (for loading from file)
    public static Task fromFileString(String fileString) {
        String[] parts = fileString.split("\\|");
        if (parts.length == 3) {
            Task task = new Task(parts[0], parts[1]);
            task.setComplete(Boolean.parseBoolean(parts[2]));
            return task;
        }
        return null;
    }

    @Override
    public String toString() {
        String status = isComplete ? "[X]" : "[ ]";
        return status + " " + description + " (Priority: " + priority + ")";
    }

    public String toJson() {
        return String.format("{\"description\": \"%s\", \"priority\": \"%s\", \"isComplete\": %b}",
                description.replace("\"", "\\\""), priority.replace("\"", "\\\""), isComplete);
    }
}
