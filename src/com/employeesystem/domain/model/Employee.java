package com.employeesystem.domain.model;

/**
 * Represents an employee entity in the domain.
 * This is an immutable data class.
 * Using a Java Record (since Java 16) for conciseness and immutability.
 * It automatically provides a constructor, getters, equals(), hashCode(), and toString().
 *
 * @param name       The name of the employee.
 * @param age        The age of the employee.
 * @param department The department the employee works in.
 * @param salary     The salary of the employee.
 */
public record Employee(String name, int age, String department, double salary) {

    @Override
    public String toString() {
        return "Employee{" +
                "name='" + name() + '\'' +
                ", age=" + age +
                ", department='" + department() + '\'' +
                ", salary=" + String.format("%.2f", salary()) +
                '}';
    }
}