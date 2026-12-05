package Dailytask.Day17;

import java.util.List;

sealed interface Shape permits Circle, Rectangle, Triangle {
    double area();
}

record Circle(double radius) implements Shape {

    Circle {
        if (radius <= 0) {
            throw new IllegalArgumentException("Radius must be positive.");
        }
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

record Rectangle(double length, double width) implements Shape {

    Rectangle {
        if (length <= 0 || width <= 0) {
            throw new IllegalArgumentException(
                    "Rectangle dimensions must be positive."
            );
        }
    }

    @Override
    public double area() {
        return length * width;
    }
}

record Triangle(double base, double height) implements Shape {

    Triangle {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Triangle dimensions must be positive."
            );
        }
    }

    @Override
    public double area() {
        return 0.5 * base * height;
    }
}

record Invoice(String customerName, double amount) {

    Invoice {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name cannot be empty."
            );
        }

        if (amount < 0) {
            throw new IllegalArgumentException(
                    "Invoice amount cannot be negative."
            );
        }

        customerName = customerName.strip();
    }

    String createEmailMessage() {
        return """
                Hello %s,

                Your invoice has been generated successfully.
                Amount due: Rs. %.2f

                Thank you for choosing our service.
                """.formatted(customerName, amount);
    }
}

public class ModernJavaLab {

    public static void main(String[] args) {

        // Use var when the assigned value makes the type clear.
        var shapes = List.of(
                new Circle(5),
                new Rectangle(4, 6),
                new Triangle(3, 8)
        );

        System.out.println("===== SHAPE AREA REPORT =====");

        for (Shape shape : shapes) {
            // Pattern matching switch is a preview feature in Java 21.
            double area = switch (shape) {
                case Circle circle ->
                        Math.PI * circle.radius() * circle.radius();

                case Rectangle rectangle ->
                        rectangle.length() * rectangle.width();

                case Triangle triangle ->
                        0.5 * triangle.base() * triangle.height();
            };

            System.out.printf(
                    "%-12s Area: %.2f%n",
                    shape.getClass().getSimpleName(),
                    area
            );
        }

        // Text blocks make multi-line messages easier to read.
        Invoice invoice = new Invoice("  Anu  ", 2450.50);

        System.out.println("\n===== INVOICE EMAIL =====");
        System.out.println(invoice.createEmailMessage());

        // List.of creates an immutable list.
        List<String> subjects = List.of(
                "Java",
                "Database",
                "Spring Boot"
        );

        System.out.println("Subjects: " + subjects);

        try {
            subjects.add("React");
        } catch (UnsupportedOperationException exception) {
            System.out.println(
                    "List.of() does not allow adding new elements."
            );
        }

        // strip() removes surrounding spaces and isBlank() checks empty text.
        String userInput = "     ";

        if (userInput.isBlank()) {
            System.out.println("Input validation: Name cannot be blank.");
        }

        String cleanedName = "   Janus Jenin   ".strip();

        System.out.println("Cleaned name: " + cleanedName);
    }
}
