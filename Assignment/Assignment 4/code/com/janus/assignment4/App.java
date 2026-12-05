package com.janus.assignment4;

import java.util.List;

public class App {

    public static void main(String[] args) {
        List<Student> students = List.of(
                new Student(101, "Arun", 80),
                new Student(102, "Meena", 70),
                new Student(103, "Kavin", 90)
        );

        ResultCalculator calculator = new ResultCalculator();
        double average = calculator.calculateAverage(students);

        System.out.println("Student Result Summary");
        System.out.println("----------------------");
        System.out.printf("Number of students: %d%n", students.size());
        System.out.printf("Average mark: %.2f%n", average);
        System.out.println("Overall result: " + calculator.getResult(average));
    }
}
