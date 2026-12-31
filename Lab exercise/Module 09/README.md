# Module 9 — SOLID Principles and Design Patterns

## Learning Outcome
Write code that is easier to understand, extend, test, and maintain.

## 1. Core Notes — SOLID Principles

1. **Single Responsibility Principle (SRP):** A class should have one main responsibility.
2. **Open/Closed Principle (OCP):** Code should allow new features through extension without repeatedly changing stable code.
3. **Liskov Substitution Principle (LSP):** A child class should work correctly wherever its parent type is expected.
4. **Interface Segregation Principle (ISP):** Use small, focused interfaces instead of one large interface.
5. **Dependency Inversion Principle (DIP):** High-level classes should depend on abstractions, not directly on concrete classes.

## 2. Common Design Patterns

| Pattern | Purpose |
|---|---|
| Repository | Separates data access from business logic |
| Factory | Creates objects in one place |
| Singleton | Provides one shared instance |
| Adapter | Makes two different interfaces work together |
| Strategy | Allows different algorithms to be selected |
| Builder | Creates complex objects step by step |

Patterns should solve a real problem. Do not add a pattern when a simple solution is enough.

## 3. Instructor Practical — Payment Strategy

The checkout service uses the PaymentStrategy interface. It does not need to know the exact payment implementation.

**PaymentStrategy.java**

```java
public interface PaymentStrategy {
    void pay(double amount);
}
```

**CardPayment.java**

```java
public class CardPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid by card: " + amount);
    }
}
```

**UpiPayment.java**

```java
public class UpiPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        System.out.println("Paid by UPI: " + amount);
    }
}
```

**CheckoutService.java**

```java
public class CheckoutService {
    private final PaymentStrategy paymentStrategy;

    public CheckoutService(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    public void checkout(double amount) {
        paymentStrategy.pay(amount);
    }
}
```

**Main.java**

```java
public class Main {
    public static void main(String[] args) {
        PaymentStrategy payment = new UpiPayment();
        CheckoutService checkout = new CheckoutService(payment);
        checkout.checkout(500);
    }
}
```

**Expected output**

```text
Paid by UPI: 500.0
```

To use card payment, create the service with `new CardPayment()` instead. The checkout service does not need to change.

## 4. Student Lab Exercises — Solutions

### Exercise 1: Identify an SRP violation

**Problem:** One class validates student input, saves student data, and sends an email.

**Why is it a violation?**  
The class has three different responsibilities. A change to validation, database storage, or email sending can require changes to the same class.

**Better design:**

- `StudentValidator` — validates student details.
- `StudentRepository` — saves student details.
- `EmailService` — sends email messages.
- `StudentService` — coordinates the required operations.

### Exercise 2: Select a pattern for interchangeable discount algorithms

**Answer: Strategy Pattern.**

Create a `DiscountStrategy` interface and separate implementations such as `FestivalDiscount` and `StudentDiscount`. The checkout service can use the required strategy without containing many discount conditions.

## 5. Quick Knowledge Check — Answers

1. **State the five SOLID principles.**  
   Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, and Dependency Inversion.

2. **How does Strategy reduce conditional complexity?**  
   It moves each algorithm into a separate class. The application selects the required strategy instead of using many if-else conditions.

3. **When can Singleton make testing harder?**  
   When many classes depend on its shared global state. Tests can affect each other, and replacing the instance with a test object can be difficult.

**Result:** SOLID principles and suitable design patterns make applications easier to maintain and extend.
