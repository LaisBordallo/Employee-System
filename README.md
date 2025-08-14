# Employee Data Processing System

This project is a Java desktop application that demonstrates the processing and analysis of an employee dataset, using modern Java concepts and robust software architecture principles.

The main goal is to serve as a practical and educational example of using the **`Function` Interface**, the **Streams API**, and **Hexagonal Architecture (Ports and Adapters)** in a real-world scenario.

## ✨ Features

The application offers a graphical user interface (GUI) to perform the following operations:

- **Data Management (CRUD):** Add, edit, and remove employees through an interactive interface.
- **Data Visualization:** Displays the employee list in a sortable table, which is automatically loaded on startup.
- **Data Transformation:** Uses `Function<T, R>` to concatenate the name and department of each employee.
- **Dynamic Filtering:** Filters employees based on an age threshold entered by the user.
- **Aggregate Calculations:** Calculates the average salary of all employees.
- **Advanced Grouping:** Groups employees by department.
- **Statistical Analysis:** Calculates detailed salary statistics (count, average, sum, min, max) for each department.
- **Lazy Evaluation Demo:** Includes an operation that visually demonstrates the concept of lazy evaluation and short-circuiting in Streams.
- **Educational Explanations:** The UI itself contains sections that explain the concepts of `Function` and `Streams`.
- **Integrated Documentation:** Includes an "About this Project" button that displays the content of this README.

## 🏛️ Architecture

The system is structured using **Hexagonal Architecture (Ports and Adapters)**. This approach decouples the core business logic from external dependencies (like UI, databases, etc.), resulting in a more testable, flexible, and maintainable system.

The package structure reflects this separation:

### Folder Structure

```
src
└── com
    └── employeesystem
        ├── adapter
        │   ├── in
        │   │   └── ui
        │   │       ├── EmployeeDialog.java
        │   │       ├── EmployeeFrame.java
        │   │       └── EmployeeTableModel.java
        │   └── out
        │       └── persistence
        │           └── InMemoryEmployeeRepository.java
        ├── application
        │   └── service
        │       └── EmployeeService.java
        └── domain
            ├── model
            │   └── Employee.java
            └── port
                ├── in
                │   └── EmployeeUseCase.java
                └── out
                    └── EmployeeRepository.java
```

- **`com.employeesystem.domain`**: The application's core.
  - **`model`**: Contains the business entities (`Employee` record).
  - **`port.in`**: Defines the use case interfaces (`EmployeeUseCase`), which are the entry ports for the business logic.
  - **`port.out`**: Defines the repository interfaces (`EmployeeRepository`), which are the exit ports for data persistence.

- **`com.employeesystem.application`**: The application layer.
  - **`service`**: Contains the use case implementations (`EmployeeService`), where the Stream logic is orchestrated.

- **`com.employeesystem.adapter`**: The adapters that implement the ports.
  - **`in.ui`**: Input adapters (Driving Adapters).
    - `EmployeeFrame`: The graphical user interface (GUI) with Swing.
    - `EmployeeTableModel`: An adapter to connect the employee list to a `JTable`.
    - `EmployeeDialog`: A modal dialog for the employee creation and editing form.
  - **`out.persistence`**: Output adapters (Driven Adapters).
    - `InMemoryEmployeeRepository`: An implementation that provides data from an in-memory list.

## 🚀 How to Run

1.  **Prerequisites:**
    - JDK 17 or higher installed.

2.  **Compilation and Execution:**
    - Ensure your development environment (IDE) is configured to compile Java projects.
    - Run the `Main` class that contains the `main` method.

    ```java
    // Located at: C:/Users/Liz/Employees System/src/Main.java
    public class Main {
        public static void main(String[] args) {
            // ...
        }
    }
    ```

3.  **Interaction:**
    - The application window will open, already displaying the employee list in the table.
    - Use the buttons in the grouped panels to perform the different data operations.
    - Use the "Add", "Edit", and "Delete" buttons to manage the table records.

## 🛠️ Technologies Used

- **Java 17+**:
  - **Streams API**: For declarative and efficient data processing.
  - **`Function` Interface**: For data transformations.
  - **Records**: For creating concise, immutable data classes.
  - **Optional**: For safer handling of potentially null values.
- **Java Swing**: For the graphical user interface (GUI).
  - **SwingWorker**: To ensure the UI remains responsive during long-running operations.
  - **CardLayout**: To switch between different view panels (text and table).

---

*This project was developed as a demonstration of software engineering skills, focusing on clean code, solid architecture, and the effective use of modern Java platform features.*