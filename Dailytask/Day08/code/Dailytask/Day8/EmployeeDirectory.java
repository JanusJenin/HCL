package Dailytask.Day8;

import java.util.*;

class Employee implements Comparable<Employee> {

    private final int id;
    private final String name, department;
    private final double salary;

    Employee(int id, String name, String department, double salary) {
        this.id=id;
        this.name=name;
        this.department=department;
        this.salary=salary;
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

    public int compareTo(Employee other) {
        return Integer.compare(id, other.id);
    }

    public boolean equals(Object o) {
        return o instanceof Employee e && id==e.id;
    }

    public int hashCode() {
        return Integer.hashCode(id);
    }

    public String toString() {
        return id+" | "+name+" | "+department+" | Rs."+salary;
    }

}

public class EmployeeDirectory {

    public static void main(String[] args) {

        Employee[] employees= {
            new Employee(104, "Anu", "HR", 42000), new Employee(101, "Bala", "IT", 55000), new Employee(103, "Charan",
            "IT", 62000), new Employee(102, "Divya", "Finance", 48000), new Employee(105, "Ezhil", "HR", 45000)
        }
        ;

        Map<Integer, Employee> directory=new HashMap<>();
        Map<String, Integer> counts=new HashMap<>();

        for(Employee e:employees) {
            directory.put(e.getId(), e);
            counts.merge(e.getDepartment(), 1, Integer::sum);
        }

        System.out.println("Find ID 103: "+directory.get(103));

        System.out.println("Sorted IDs: "+new TreeMap<>(directory).values());

        System.out.println("Department counts: "+new TreeMap<>(counts));

        Comparator<Employee> salaryDesc=Comparator.comparingDouble(Employee::getSalary).reversed();

        Comparator<Employee> salaryThenName=Comparator.comparingDouble(Employee::getSalary).thenComparing(Employee::getName);

        System.out.println("Salary high to low:");

        Arrays.stream(employees).sorted(salaryDesc).forEach(System.out::println);

        System.out.println("Salary then name:");

        Arrays.stream(employees).sorted(salaryThenName).forEach(System.out::println);

    }

}
