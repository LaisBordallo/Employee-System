package com.employeesystem.adapter.in.ui;

import com.employeesystem.domain.model.Employee;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * A TableModel to adapt a List of Employee objects for use in a JTable.
 * This demonstrates the Adapter pattern within the UI layer.
 */
public class EmployeeTableModel extends AbstractTableModel {

    private final List<Employee> employees;
    private final String[] columnNames = {"Name", "Age", "Department", "Salary"};

    public EmployeeTableModel() {
        this.employees = new ArrayList<>();
    }

    /**
     * Clears the current data and sets new employee data, then fires a table data changed event.
     * @param employees The new list of employees to display.
     */
    public void setEmployees(List<Employee> employees) {
        this.employees.clear();
        this.employees.addAll(employees);
        fireTableDataChanged(); // Notify the JTable that the data has changed
    }

    public Employee getEmployeeAt(int rowIndex) {
        return employees.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return employees.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Employee employee = employees.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> employee.name();
            case 1 -> employee.age();
            case 2 -> employee.department();
            case 3 -> String.format("$%,.2f", employee.salary()); // Format salary for display
            default -> null;
        };
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 1 ? Integer.class : String.class;
    }
}