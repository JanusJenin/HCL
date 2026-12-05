package com.janus.assignment4;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultCalculatorTest {

    private final ResultCalculator calculator = new ResultCalculator();

    @Test
    void calculatesAverageOfStudents() {
        List<Student> students = List.of(
                new Student(1, "Arun", 80),
                new Student(2, "Meena", 70),
                new Student(3, "Kavin", 90)
        );

        assertEquals(80.0, calculator.calculateAverage(students));
    }

    @Test
    void returnsZeroForEmptyList() {
        assertEquals(0.0, calculator.calculateAverage(List.of()));
    }

    @Test
    void identifiesPassAndFail() {
        assertEquals("Pass", calculator.getResult(65));
        assertEquals("Fail", calculator.getResult(40));
    }
}
