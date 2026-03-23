# ShadowDesk – Intelligent Background Activity Monitoring System

## Overview
ShadowDesk is a secure, offline desktop application that monitors background system activities, detects abnormal behavior, and generates alerts using Java-based technologies.

## Project Structure
The project follows a modular layered architecture:

*   `src/application`: Main entry point.
*   `src/ui`: JavaFX Controllers and Views.
*   `src/monitoring`: Background threads for system monitoring (Process, Resource, File).
*   `src/detection`: Anomaly detection logic.
*   `src/database`: SQLite database connectivity.
*   `src/security`: Authentication modules.
*   `src/utils`: Helper classes.
*   `src/model`: Data models.

## Setup Instructions
1.  **JavaFX**: Ensure you have JavaFX SDK 17 downloaded and configured.
2.  **Database**: The SQLite database will be auto-generated in `resources/database/`.
3.  **Libraries**: Place `sqlite-jdbc.jar` in the `lib/` folder.

## Running the Application

### Option 1: Using Maven (Recommended)
This project is built with Maven. To run it, you need to have Maven installed and added to your system PATH.

1.  Open a terminal in the project root directory.
2.  Run the following command:
    ```bash
    mvn clean javafx:run
    ```

### Option 2: Using IDE (VS Code / IntelliJ)
1.  Open the project in your IDE.
2.  Ensure the IDE detects the `pom.xml` file and imports Maven dependencies.
3.  Navigate to `src/application/Main.java`.
4.  Right-click and select "Run Main.main()".

### Troubleshooting

**Error: "JavaFX runtime components are missing, and are required to run this application"**
This happens because `Main.java` extends `Application`. The Java Virtual Machine (JVM) checks for JavaFX modules before loading the class. To fix this:
*   **Run `src/application/Launcher.java` instead of `Main.java`.**
*   The `Launcher` class does not extend `Application`, bypassing the strict module check and allowing the application to start correctly.

**"mvn: command not found"**
If you encounter this, you need to install Maven:
1.  Download Maven from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi).
2.  Extract the archive.
3.  Add the `bin` directory from the extracted folder to your System Environment Variables (Path).
4.  Restart your terminal/IDE.
