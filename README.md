# TaskMaster

TaskMaster is a robust, command-line interface (CLI) task management application built with Java. It is designed to help users organize their day-to-day activities efficiently by allowing them to create, track, and prioritize tasks directly from their terminal.

## Key Features

*   **Task Creation**: Easily add new tasks with descriptions and priority levels (High, Medium, Low).
*   **Persistent Storage**: All tasks are automatically saved to a local file (`data/tasks.txt`), ensuring your data is never lost between sessions.
*   **Task Tracking**: View your complete list of tasks and mark them as "Complete" when finished.
*   **Management**: Delete tasks that are no longer needed to keep your list clean.
*   **Interactive Menu**: Simple, number-based menu navigation for ease of use.

## Usage

### Prerequisites
*   Java Development Kit (JDK) 8 or higher.

### How to Run

1.  **Navigate to the project directory:**
    ```powershell
    cd TaskMaster
    ```

2.  **Compile the source code:**
    ```powershell
    javac -d bin src/*.java
    ```

3.  **Start the application:**
    ```powershell
    java -cp bin Main
    ```

## Note on Exiting
To exit the application safely and ensure all data is saved, please use **Option 5 (Exit)** from the main menu rather than forcing the application to close (Ctrl+C).
