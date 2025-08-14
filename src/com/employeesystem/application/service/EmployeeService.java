package com.employeesystem.application.service;

import com.employeesystem.domain.model.Employee;
import com.employeesystem.domain.port.in.EmployeeUseCase;
import com.employeesystem.domain.port.out.EmployeeRepository;

import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.DoubleSummaryStatistics;

/**
 * Service class that implements the EmployeeUseCase port.
 * It orchestrates the business logic for employee operations.
 */
public class EmployeeService implements EmployeeUseCase {

    private final EmployeeRepository employeeRepository;

    // This function takes an Employee and returns their name and department concatenated.
    private static final Function<Employee, String> NAME_AND_DEPARTMENT_EXTRACTOR =
            employee -> employee.name() + " (" + employee.department() + ")";

    /**
     * Constructs the service with a dependency on the EmployeeRepository.
     * This uses dependency injection to decouple the service from the data source implementation.
     *
     * @param employeeRepository The repository to fetch employee data from.
     */
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    /**
     * {@inheritDoc}
     * This method demonstrates the use of Function and stream's map operation.
     */
    @Override
    public List<String> getEmployeeNameAndDepartment() {
        // Use a stream to apply the function to each employee and collect the results.
        return employeeRepository.findAll().stream()
                .map(NAME_AND_DEPARTMENT_EXTRACTOR)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     * This method demonstrates a terminal operation for calculating an average.
     */
    @Override
    public double calculateAverageSalary() {
        return employeeRepository.findAll().stream()
                .mapToDouble(Employee::salary) // Efficiently map to a DoubleStream
                .average()
                .orElse(0.0); // Handle case where the list might be empty
    }

    @Override
    public List<Employee> findEmployeesOlderThan(int ageThreshold) {
        return employeeRepository.findAll().stream()
                .filter(employee -> employee.age() > ageThreshold) // Filter based on the age threshold
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     * This method uses peek() to show which elements are being processed,
     * demonstrating that the stream stops as soon as findFirst() is satisfied.
     */
    @Override
    public Optional<String> findFirstHighEarningEngineer() {
        StringBuilder log = new StringBuilder("Operation Log:\n");

        Optional<Employee> foundEmployee = employeeRepository.findAll().stream()
                .filter(e -> "Engineering".equals(e.department()))
                .peek(e -> log.append("  - Filtering, found engineer: ").append(e.name()).append("\n"))
                .filter(e -> e.salary() > 100000)
                .peek(e -> log.append("  - Found high-earning engineer: ").append(e.name()).append(". Halting stream.\n"))
                .findFirst(); // Short-circuiting terminal operation

        return foundEmployee.map(employee -> log.append("\nResult: ").append(employee.toString()).toString());
    }

    /**
     * {@inheritDoc}
     * This method uses the powerful Collectors.groupingBy to categorize data.
     */
    @Override
    public Map<String, List<Employee>> groupEmployeesByDepartment() {
        return employeeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Employee::department));
    }

    /**
     * {@inheritDoc}
     * This method uses a combination of groupingBy and summarizingDouble collectors.
     */
    @Override
    public Map<String, DoubleSummaryStatistics> getSalaryStatisticsByDepartment() {
        return employeeRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Employee::department,
                        Collectors.summarizingDouble(Employee::salary)
                ));
    }

    @Override
    public void saveEmployee(Employee employee) {
        employeeRepository.save(employee);
    }

    @Override
    public void deleteEmployee(String employeeName) {
        employeeRepository.delete(employeeName);
    }
}