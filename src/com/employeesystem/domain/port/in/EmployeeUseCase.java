package com.employeesystem.domain.port.in;

import com.employeesystem.domain.model.Employee;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Map;

/**
 * Input Port for employee-related operations.
 * This interface defines the available use cases for the application.
 */
public interface EmployeeUseCase {

    /**
     * Retrieves a list of all employees.
     *
     * @return A list of all employees.
     */
    List<Employee> findAll();

    /**
     * Generates a list of strings, where each string is a concatenation
     * of an employee's name and department.
     *
     * @return A list of strings, each with an employee's name and department.
     */
    List<String> getEmployeeNameAndDepartment();

    /**
     * Calculates the average salary of all employees.
     *
     * @return The average salary.
     */
    double calculateAverageSalary();

    /**
     * Finds employees older than a given age.
     * @param ageThreshold The age to filter by.
     * @return A list of employees older than the threshold.
     */
    List<Employee> findEmployeesOlderThan(int ageThreshold);

    /**
     * Finds the first employee matching specific criteria, demonstrating lazy evaluation.
     * @return An Optional containing the first high-earning engineer, or empty if none found.
     *         The String contains a log of the operations to show laziness.
     */
    Optional<String> findFirstHighEarningEngineer();

    /**
     * Groups employees by their department.
     * This demonstrates advanced stream collection capabilities.
     *
     * @return A map where keys are department names and values are lists of employees.
     */
    Map<String, List<Employee>> groupEmployeesByDepartment();

    /**
     * Calculates salary statistics (count, sum, min, average, max) for each department.
     * This demonstrates advanced data aggregation.
     * @return A map where keys are department names and values are salary statistics.
     */
    Map<String, DoubleSummaryStatistics> getSalaryStatisticsByDepartment();

    /**
     * Saves (creates or updates) an employee.
     * @param employee The employee to be saved.
     */
    void saveEmployee(Employee employee);

    /**
     * Deletes an employee by their name.
     * @param employeeName The name of the employee to delete.
     */
    void deleteEmployee(String employeeName);
}