import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TaskManager taskManager = new TaskManager();

        System.out.println("Welcome to TaskMaster!");

        while (true) {
            printMenu();
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter task description: ");
                    String description = scanner.nextLine();
                    System.out.print("Enter priority (High/Medium/Low): ");
                    String priority = scanner.nextLine();
                    taskManager.addTask(description, priority);
                    break;
                case "2":
                    taskManager.listTasks();
                    break;
                case "3":
                    taskManager.listTasks();
                    System.out.print("Enter task number to mark complete: ");
                    try {
                        int index = Integer.parseInt(scanner.nextLine()) - 1;
                        taskManager.markTaskComplete(index);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number.");
                    }
                    break;
                case "4":
                    taskManager.listTasks();
                    System.out.print("Enter task number to delete: ");
                    try {
                        int index = Integer.parseInt(scanner.nextLine()) - 1;
                        taskManager.deleteTask(index);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number.");
                    }
                    break;
                case "5":
                    System.out.println("Exiting TaskMaster. Goodbye!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Add Task");
        System.out.println("2. View Tasks");
        System.out.println("3. Mark Task Complete");
        System.out.println("4. Delete Task");
        System.out.println("5. Exit");
    }
}
