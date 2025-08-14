package com.employeesystem.adapter.in.ui;

import com.employeesystem.domain.model.Employee;
import com.employeesystem.domain.port.in.EmployeeUseCase;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * GUI Driving Adapter for the Employee System.
 * This class creates and manages the main application window using Java Swing.
 * It interacts with the application core through the EmployeeUseCase port.
 */
public class EmployeeFrame extends JFrame {

    private final EmployeeUseCase employeeUseCase;
    private final JTextArea outputArea;
    private final JTextField ageThresholdField;
    private final JTable employeeTable;
    private final EmployeeTableModel tableModel;
    private final JPanel topPanel;
    private final JPanel centerPanel;
    private final CardLayout cardLayout;
    private final List<Component> interactiveControls = new ArrayList<>();

    private static final String TEXT_VIEW = "TEXT_VIEW";
    private static final String TABLE_VIEW = "TABLE_VIEW";

    // --- Constants for Explanations to keep the constructor clean ---
    private static final String FUNCTION_INTERFACE_EXPLANATION = """
            --- Summary: The `Function<T, R>` Interface in Java ---

            [Purpose]
            The `java.util.function.Function<T, R>` interface is a core functional interface
            introduced in Java 8. Its primary purpose is to represent a function that accepts
            one argument of type `T` and produces a result of type `R`. It is a generic
            concept of transformation: turning one thing into another.

            [Characteristics]
            - It is a functional interface, meaning it has only one abstract method.
            - The single abstract method is `R apply(T t)`.
            - `T` is the type of the input to the function.
            - `R` is the type of the result of the function.
            - It can be implemented using a lambda expression, a method reference, or a
              traditional anonymous class.

            [Usage in this Program]
            In our `EmployeeService`, we used a `Function<Employee, String>` to solve the
            first requirement.

            Function<Employee, String> nameAndDepartmentExtractor =
                    employee -> employee.name() + " (" + employee.department() + ")";

            This function takes an `Employee` object as input (`T`) and produces a
            formatted `String` as output (`R`). We then used this function within the
            `stream().map()` operation. The `map` operation applies this function to every
            `Employee` in the stream, transforming the `Stream<Employee>` into a
            `Stream<String>`. This is a perfect example of its intended use: performing
            efficient, readable, and declarative data transformations.
            """;

    private static final String STREAMS_EXPLANATION = """
            --- Summary: The Concept of Streams in Java ---

            [Purpose]
            A Stream is a sequence of elements from a source that supports aggregate operations.
            It is not a data structure that stores elements; instead, it carries values
            from a source (like a Collection) through a pipeline of computational operations.

            [Characteristics]
            - Pipelining: Many stream operations return a stream themselves, allowing
              operations to be chained. This forms a pipeline.
            - Internal Iteration: Unlike collections that are iterated externally (e.g., with a for-loop),
              Stream operations do the iteration for you behind the scenes.
            - Lazy Evaluation: Intermediate operations (like `filter`, `map`, `peek`) are not
              executed until a terminal operation (like `collect`, `forEach`, `findFirst`) is invoked.
              This allows for significant performance optimizations.
            - Short-circuiting: Some terminal operations (like `findFirst`, `anyMatch`) can
              return a result without processing the entire stream. Our "Demo: Lazy Find First"
              button demonstrates this.

            [Usage in this Program]
            We use streams extensively to process the employee list. We chain `filter()` and `map()` (intermediate ops) and then use `collect()` or `average()` (terminal ops) to get a final result. This leads to more readable, declarative, and often more performant code than traditional loops.
            """;

    /**
     * Constructs the main application frame.
     *
     * @param employeeUseCase The application service that provides the business logic.
     */
    public EmployeeFrame(EmployeeUseCase employeeUseCase) {
        this.employeeUseCase = employeeUseCase;

        // --- Frame Setup ---
        setTitle("Employee Data Processing System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window
        
        // --- Main Panel ---
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(mainPanel);

        // --- Center Panel for Output (can be text or table) ---
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        outputArea = new JTextArea("Welcome! Click a button to perform an action.");
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane textScrollPane = new JScrollPane(outputArea);

        tableModel = new EmployeeTableModel();
        employeeTable = new JTable(tableModel);
        employeeTable.setAutoCreateRowSorter(true); // Adds sorting capability
        JScrollPane tableScrollPane = new JScrollPane(employeeTable);

        centerPanel.add(textScrollPane, TEXT_VIEW);
        centerPanel.add(tableScrollPane, TABLE_VIEW);

        // --- Top-level panel for all controls ---
        topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // --- Group 1: Data Operations ---
        JPanel dataOpsPanel = new JPanel(new GridLayout(0, 3, 8, 8));
        dataOpsPanel.setBorder(BorderFactory.createTitledBorder("Data Operations"));
        JButton btnShowNames = new JButton("Show Names & Departments");
        JButton btnCalcAvgSalary = new JButton("Calculate Average Salary");
        JButton btnGetStats = new JButton("Get Salary Statistics");
        JButton btnGroup = new JButton("Group by Department");
        JButton btnLazyFind = new JButton("Demo: Lazy Find First");
        dataOpsPanel.add(btnShowNames);
        dataOpsPanel.add(btnCalcAvgSalary);
        dataOpsPanel.add(btnGetStats);
        dataOpsPanel.add(btnGroup);
        dataOpsPanel.add(btnLazyFind);

        // --- Group 2: Dynamic Filtering ---
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Dynamic Filtering"));
        filterPanel.add(new JLabel("Age Threshold: "));
        ageThresholdField = new JTextField("30", 5);
        ageThresholdField.setMaximumSize(ageThresholdField.getPreferredSize());
        filterPanel.add(ageThresholdField);
        JButton btnFilterByAge = new JButton("Find Employees Older Than");
        filterPanel.add(btnFilterByAge);
        
        // --- Group 3: Learn More ---
        JPanel learnMorePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        learnMorePanel.setBorder(BorderFactory.createTitledBorder("Learn More"));
        JButton btnShowFuncExplanation = new JButton("Explain Function<T,R>");
        JButton btnShowStreamExplanation = new JButton("Explain Streams");
        JButton btnShowReadme = new JButton("About this Project");
        learnMorePanel.add(btnShowFuncExplanation);
        learnMorePanel.add(btnShowStreamExplanation);
        learnMorePanel.add(btnShowReadme);

        // --- Add groups to the top panel ---
        topPanel.add(dataOpsPanel);
        topPanel.add(filterPanel);
        topPanel.add(learnMorePanel);

        // --- Group 4: CRUD Operations ---
        JPanel crudPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        crudPanel.setBorder(BorderFactory.createTitledBorder("Manage Employees"));
        JButton btnAdd = new JButton("Add New");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);
        crudPanel.add(btnAdd);
        crudPanel.add(btnEdit);
        crudPanel.add(btnDelete);

        topPanel.add(crudPanel);

        // --- Bottom Panel for utility buttons ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnClear = new JButton("Clear Output");
        bottomPanel.add(btnClear);

        // --- Add panels to the main frame ---
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // --- Populate list of controls to be enabled/disabled ---
        interactiveControls.add(btnShowNames);
        interactiveControls.add(btnCalcAvgSalary);
        interactiveControls.add(btnGetStats);
        interactiveControls.add(btnGroup);
        interactiveControls.add(btnLazyFind);
        interactiveControls.add(ageThresholdField);
        interactiveControls.add(btnFilterByAge);
        interactiveControls.add(btnShowFuncExplanation);
        interactiveControls.add(btnShowStreamExplanation);
        interactiveControls.add(btnShowReadme);
        interactiveControls.add(btnAdd);
        interactiveControls.add(btnEdit);
        interactiveControls.add(btnDelete);
        interactiveControls.add(btnClear);

        // --- Action Listeners ---
        btnShowNames.addActionListener(e -> executeTask(employeeUseCase::getEmployeeNameAndDepartment, this::displayStringList));
        btnCalcAvgSalary.addActionListener(e -> executeTask(employeeUseCase::calculateAverageSalary, this::displayAverageSalary));
        btnGetStats.addActionListener(e -> executeTask(employeeUseCase::getSalaryStatisticsByDepartment, this::displaySalaryStatistics));
        btnGroup.addActionListener(e -> executeTask(employeeUseCase::groupEmployeesByDepartment, this::displayGroupedEmployees));
        btnLazyFind.addActionListener(e -> executeTask(employeeUseCase::findFirstHighEarningEngineer, this::displayLazyFind));
        btnFilterByAge.addActionListener(e -> executeFilterTask());
        btnShowFuncExplanation.addActionListener(e -> showTextView(FUNCTION_INTERFACE_EXPLANATION));
        btnShowStreamExplanation.addActionListener(e -> showTextView(STREAMS_EXPLANATION));
        btnShowReadme.addActionListener(e -> showReadmeContent());
        btnAdd.addActionListener(e -> addEmployee());
        btnEdit.addActionListener(e -> editEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearOutput(true));

        // --- Table Selection Listener ---
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean rowIsSelected = employeeTable.getSelectedRow() != -1;
                btnEdit.setEnabled(rowIsSelected);
                btnDelete.setEnabled(rowIsSelected);
            }
        });
        loadInitialData();
    }

    /**
     * Executes a task in the background using SwingWorker.
     * @param task The supplier function to execute in the background (e.g., a use case method).
     * @param onComplete The consumer function to handle the result on the EDT.
     * @param <T> The type of the result.
     */
    private <T> void executeTask(java.util.function.Supplier<T> task, java.util.function.Consumer<T> onComplete) {
        setControlsEnabled(false);
        showTextView("Processing, please wait...");

        SwingWorker<T, Void> worker = new SwingWorker<>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.get();
            }

            @Override
            protected void done() {
                try {
                    onComplete.accept(get());
                } catch (Exception e) {
                    e.printStackTrace();
                    Throwable cause = e.getCause();
                    showTextView("An error occurred: " + (cause != null ? cause.getMessage() : e.getMessage()));
                } finally {
                    setControlsEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // This ensures the JScrollPane scrolls the view to the top.
    private void showTextView(String content) {
        outputArea.setText(content);
        outputArea.setCaretPosition(0);
        cardLayout.show(centerPanel, TEXT_VIEW);
    }

   // Displays a list of strings in the text area.
    private void displayStringList(List<String> nameAndDeptList) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- [1] Employee Names and Departments ---\n\n");
        nameAndDeptList.forEach(line -> sb.append(line).append("\n"));
        showTextView(sb.toString());
    }

    // Displays  the average salary.
    private void displayAverageSalary(Double averageSalary) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- [2] Average Employee Salary ---\n\n");
        sb.append(String.format("The average salary is: $%.2f%n", averageSalary));
        showTextView(sb.toString());
    }

    /**
     * Special handler for the filter task which needs a parameter.
     */
    private void executeFilterTask() {
        try {
            int ageThreshold = Integer.parseInt(ageThresholdField.getText().trim());
            executeTask(() -> employeeUseCase.findEmployeesOlderThan(ageThreshold), this::displayEmployeesInTable);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid age. Please enter a valid number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Displays a list of employees in the JTable.
    private void displayEmployeesInTable(List<Employee> employees) {
        tableModel.setEmployees(employees);
        cardLayout.show(centerPanel, TABLE_VIEW);
    }

    // Displays the result of the lazy find operation.
    private void displayLazyFind(Optional<String> result) {
        showTextView(result.orElse("No high-earning engineer found matching the criteria (Department: Engineering, Salary > 100k)."));
    }

    /**
     * Formats and displays employees grouped by department.
     */
    private void displayGroupedEmployees(Map<String, List<Employee>> groupedData) {
        StringBuilder sb = new StringBuilder("Employees Grouped by Department:\n\n");
        groupedData.forEach((dept, empList) -> {
            sb.append("--- ").append(dept).append(" ---\n");
            empList.forEach(emp -> sb.append("  - ").append(emp.name()).append("\n"));
            sb.append("\n");
        });
        showTextView(sb.toString());
    }

    /**
     * Formats and displays salary statistics for each department.
     */
    private void displaySalaryStatistics(Map<String, DoubleSummaryStatistics> statsData) {
        StringBuilder sb = new StringBuilder("Salary Statistics by Department:\n\n");
        statsData.forEach((dept, stats) -> {
            sb.append("--- ").append(dept).append(" ---\n");
            sb.append(String.format("  Count: %d\n", stats.getCount()));
            sb.append(String.format("  Average Salary: $%,.2f\n", stats.getAverage()));
            sb.append(String.format("  Total Salary: $%,.2f\n", stats.getSum()));
            sb.append(String.format("  Min Salary: $%,.2f\n", stats.getMin()));
            sb.append(String.format("  Max Salary: $%,.2f\n", stats.getMax()));
            sb.append("\n");
        });
        showTextView(sb.toString());
    }

    private void addEmployee() {
        EmployeeDialog dialog = new EmployeeDialog(this, "Add New Employee", null);
        dialog.showDialog().ifPresent(newEmployee -> {
            executeTask(() -> {
                employeeUseCase.saveEmployee(newEmployee);
                // After saving, fetch the full updated list to display
                return employeeUseCase.findAll();
            }, this::displayEmployeesInTable);
        });
    }

    private void editEmployee() {
        int selectedViewRow = employeeTable.getSelectedRow();
        if (selectedViewRow == -1) return;

        // Convert view index to model index in case of sorting
        int modelRow = employeeTable.convertRowIndexToModel(selectedViewRow);
        Employee employeeToEdit = tableModel.getEmployeeAt(modelRow);

        EmployeeDialog dialog = new EmployeeDialog(this, "Edit Employee", employeeToEdit);
        dialog.showDialog().ifPresent(updatedEmployee -> {
            executeTask(() -> {
                employeeUseCase.saveEmployee(updatedEmployee);
                return employeeUseCase.findAll();
            }, this::displayEmployeesInTable);
        });
    }

    private void deleteEmployee() {
        int selectedViewRow = employeeTable.getSelectedRow();
        if (selectedViewRow == -1) return;

        int modelRow = employeeTable.convertRowIndexToModel(selectedViewRow);
        Employee employeeToDelete = tableModel.getEmployeeAt(modelRow);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + employeeToDelete.name() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            executeTask(() -> {
                employeeUseCase.deleteEmployee(employeeToDelete.name());
                return employeeUseCase.findAll();
            }, this::displayEmployeesInTable);
        }
    }

    /**
     * Initiates the process of reading and displaying the README.md file.
     */
    private void showReadmeContent() {
        executeTask(this::readReadmeFile, this::showTextView);
    }

    /**
     * Reads the README.md file from the application's resources.
     * This method is designed to be executed in a background thread.
     * @return The content of the README.md file as a single string.
     */
    private String readReadmeFile() {
        // 1. Preferred way: Try loading from classpath (works when packaged and from IDEs with resources folder)
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("README.md")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8))) {
                    // Read all lines and join them with a newline character
                    return reader.lines().collect(Collectors.joining("\n"));
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); // Log classpath reading error, but continue to fallback
        }

        // 2. Fallback: Try loading from the current working directory (project root in most IDEs)
        File readmeFile = new File("README.md");
        if (readmeFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(readmeFile, java.nio.charset.StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            } catch (IOException e) {
                e.printStackTrace();
                return "An error occurred while reading the README file from the filesystem: " + e.getMessage();
            }
        }

        // 3. If both fail, return the helpful error message.
        return "Error: README.md not found.\n\n" +
               "Please ensure the file is either:\n" +
               "  a) In the project's root directory (e.g., next to the 'src' folder).\n" +
               "  b) Inside a 'resources' folder that is marked as a source folder in your IDE.";
    }

    /**
     * Clears the output text area.
     */
    private void clearOutput(boolean showMessage) {
        if (showMessage) {
            showTextView("Output cleared. Select an operation.");
        } else {
            outputArea.setText("");
        }
        tableModel.setEmployees(new ArrayList<>()); // Also clear the table model
    }

    private void setControlsEnabled(boolean enabled) {
        interactiveControls.forEach(control -> control.setEnabled(enabled));
    }

    /**
     * Loads the initial employee data into the table when the application starts.
     */
    private void loadInitialData() {
        executeTask(employeeUseCase::findAll, this::displayEmployeesInTable);
    }
}