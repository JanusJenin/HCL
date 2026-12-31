package com.janus.assignment10;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.*;

@SpringBootApplication
public class DesignPatternsDemo {
    public static void main(String[] args) { SpringApplication.run(DesignPatternsDemo.class, args); }
}

record StudentRecord(String name, String email) {}
interface StudentStore { void save(StudentRecord student); }
@Repository
class InMemoryStudentStore implements StudentStore {
    private final List<StudentRecord> students = new ArrayList<>();
    public void save(StudentRecord student) { students.add(student); }
}
interface NotificationSender { void send(String recipient, String message); }
class ConsoleNotificationSender implements NotificationSender {
    public void send(String recipient, String message) { System.out.println("Notification queued for " + recipient); }
}
class StudentValidator {
    void validate(StudentRecord student) {
        if (student.name() == null || student.name().isBlank()) throw new IllegalArgumentException("Name is required");
        if (student.email() == null || !student.email().contains("@")) throw new IllegalArgumentException("Valid email is required");
    }
}
class StudentRegistrationService {
    private final StudentValidator validator;
    private final StudentStore store;
    private final NotificationSender sender;
    StudentRegistrationService(StudentValidator validator, StudentStore store, NotificationSender sender) {
        this.validator = validator; this.store = store; this.sender = sender;
    }
    void register(StudentRecord student) {
        validator.validate(student);
        store.save(student);
        sender.send(student.email(), "Registration completed");
    }
}

interface DiscountStrategy { BigDecimal apply(BigDecimal amount); }
class NoDiscountStrategy implements DiscountStrategy {
    public BigDecimal apply(BigDecimal amount) { return amount; }
}
class StudentDiscountStrategy implements DiscountStrategy {
    public BigDecimal apply(BigDecimal amount) { return amount.multiply(new BigDecimal("0.90")); }
}
class CheckoutService {
    private final DiscountStrategy strategy;
    CheckoutService(DiscountStrategy strategy) { this.strategy = strategy; }
    BigDecimal total(BigDecimal amount) { return strategy.apply(amount); }
}

// Factory: centralizes selection of a sender without exposing construction details.
class NotificationFactory {
    static NotificationSender create(String channel) {
        if ("console".equalsIgnoreCase(channel)) return new ConsoleNotificationSender();
        throw new IllegalArgumentException("Unsupported channel");
    }
}
// Adapter: adapts an external provider-shaped API to the application's interface.
interface ExternalMailClient { void deliverMail(String address, String text); }
class MailClientAdapter implements NotificationSender {
    private final ExternalMailClient client;
    MailClientAdapter(ExternalMailClient client) { this.client = client; }
    public void send(String recipient, String message) { client.deliverMail(recipient, message); }
}
// Builder: readable construction when a report has optional fields.
record StudentReport(String title, String studentName, String comment) {
    static Builder builder() { return new Builder(); }
    static class Builder {
        private String title = "Student Report", studentName = "Unknown", comment = "";
        Builder title(String value) { title = value; return this; }
        Builder studentName(String value) { studentName = value; return this; }
        Builder comment(String value) { comment = value; return this; }
        StudentReport build() { return new StudentReport(title, studentName, comment); }
    }
}
