package com.employeesystem.adapter.in.ui;

import com.employeesystem.domain.model.Employee;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

// A dialog for adding or editing an Employee.

public class EmployeeDialog extends JDialog {

    private final JTextField nameField = new JTextField(20);
    private final JTextField ageField = new JTextField(5);
    private final JTextField departmentField = new JTextField(20);
    private final JTextField salaryField = new JTextField(10);

    private Optional<Employee> result = Optional.empty();

    public EmployeeDialog(Frame owner, String title, Employee employeeToEdit) {
        super(owner, title, true); // true for modal

        // If editing, populate fields
        if (employeeToEdit != null) {
            nameField.setText(employeeToEdit.name());
            ageField.setText(String.valueOf(employeeToEdit.age()));
            departmentField.setText(employeeToEdit.department());
            salaryField.setText(String.format("%.2f", employeeToEdit.salary()));
        }

        setLayout(new BorderLayout(10, 10));
        add(createFormPanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("Department:"));
        panel.add(departmentField);
        panel.add(new JLabel("Salary:"));
        panel.add(salaryField);
        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);
        return panel;
    }

    private void onSave() {
        try {
            String name = nameField.getText().trim();
            int age = Integer.parseInt(ageField.getText().trim());
            String department = departmentField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());

            if (name.isEmpty() || department.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Department cannot be empty.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            result = Optional.of(new Employee(name, age, department, salary));
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Age and Salary.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Shows the dialog and returns the created/edited Employee if the user clicked "Save".
     * @return An Optional containing the Employee, or empty if canceled.
     */
    public Optional<Employee> showDialog() {
        setVisible(true);
        return result;
    }
}