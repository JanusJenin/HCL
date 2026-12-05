package com.janus.assignment4;

import java.util.List;

public class ResultCalculator {

    public double calculateAverage(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }

        double total = 0;

        for (Student student : students) {
            total += student.getMark();
        }

        return total / students.size();
    }

    public String getResult(double average) {
        if (average >= 50) {
            return "Pass";
        }

        return "Fail";
    }
}
