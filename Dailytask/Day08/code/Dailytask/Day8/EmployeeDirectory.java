package Dailytask.Day8;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

class Employee implements Comparable<Employee> {

    private final int id;
    private final String name;
    private final String department;
    private final double salary;

    Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getDepartment() {
        return department;
    }

    double getSalary() {
        return salary;
    }

    @Override
    public int compareTo(Employee other) {
        return Integer.compare(this.id, other.id);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Employee other)) {
            return false;
        }

        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + department + " | Rs." + salary;
    }
}

public class EmployeeDirectory {

    public static void main(String[] args) {

        Employee[] employees = {
                new Employee(104, "Anu", "HR", 42000),
                new Employee(101, "Bala", "IT", 55000),
                new Employee(103, "Charan", "IT", 62000),
                new Employee(102, "Divya", "Finance", 48000),
                new Employee(105, "Ezhil", "HR", 45000)
        };

        Map<Integer, Employee> directory = new HashMap<>();
        Map<String, Integer> departmentCounts = new HashMap<>();

        // Store employees by ID and count employees in each department
        for (Employee employee : employees) {
            directory.put(employee.getId(), employee);

            departmentCounts.merge(
                    employee.getDepartment(),
                    1,
                    Integer::sum
            );
        }

        System.out.println("Find ID 103: " + directory.get(103));

        System.out.println(
                "Sorted IDs: " + new TreeMap<>(directory).values()
        );

        System.out.println(
                "Department counts: " + new TreeMap<>(departmentCounts)
        );

        // Sort employees by salary in descending order
        Comparator<Employee> salaryDescending =
                Comparator.comparingDouble(Employee::getSalary).reversed();

        // Sort employees by salary and then by name
        Comparator<Employee> salaryThenName =
                Comparator.comparingDouble(Employee::getSalary)
                        .thenComparing(Employee::getName);

        System.out.println("Salary high to low:");

        Arrays.stream(employees)
                .sorted(salaryDescending)
                .forEach(System.out::println);

        System.out.println("Salary then name:");

        Arrays.stream(employees)
                .sorted(salaryThenName)
                .forEach(System.out::println);
    }
}
