# Module 1 — Modern Java (Java 8–21)

## Learning outcome

Build expressive, concise, and maintainable Java programs using modern language and library features.

## 1. Core lecture notes

### Lambda expressions
A lambda expression represents behavior as a value. It is commonly used when a functional interface is expected.

Example:
```java
Runnable task = () -> System.out.println("Task running");
task.run();
```

### Functional interfaces
A functional interface has exactly one abstract method. Common built-in functional interfaces are:

| Interface | Purpose | Example |
|---|---|---|
| `Predicate<T>` | Tests a condition and returns boolean | `mark -> mark >= 75` |
| `Function<T, R>` | Converts a value of type T to R | `name -> name.toUpperCase()` |
| `Consumer<T>` | Accepts a value and returns nothing | `name -> System.out.println(name)` |
| `Supplier<T>` | Supplies a value without taking input | `() -> "Hello"` |

### Method references
A method reference is a shorter way to refer to an existing method.

Example:
```java
names.forEach(System.out::println);
```

### Streams
Streams process collections through a pipeline.

- Intermediate operations such as `filter()` and `map()` are lazy.
- Terminal operations such as `collect()`, `count()`, and `forEach()` start processing and produce a result or side effect.
- Avoid modifying shared state inside a stream pipeline. It can cause unpredictable results, especially with parallel streams.

### Optional
`Optional<T>` represents a value that may or may not be present. It is useful for making a possibly missing return value explicit. It should not replace every null check or be used automatically for fields and method parameters.

### Date and time API
The `java.time` package provides:
- `LocalDate` — date without a time or time zone.
- `LocalTime` — time without a date or time zone.
- `LocalDateTime` — date and time without a time zone.
- `Instant` — a point on the UTC timeline.
- `ZonedDateTime` — date and time with a time zone.

### Callable, Future, and CompletableFuture
- `Callable<V>` performs a task, returns a result, and can throw checked exceptions.
- `Future<V>` represents the result of an asynchronous computation.
- `CompletableFuture<T>` supports composing and combining asynchronous operations.

### Modern Java language features
Java 8–21 introduced or standardized several useful features. Their availability depends on the Java release.

- **Records:** concise data-carrier classes.
- **Sealed classes and interfaces:** restrict which classes can extend or implement them.
- **Text blocks:** write multi-line strings using triple quotes.
- **Switch expressions:** return a value from a switch.
- **var:** lets the compiler infer a local variable's type.
- **Pattern matching:** combines type checking and conversion more concisely.

### Unmodifiable collections
`List.of()` and `Map.of()` create unmodifiable collections. They reject null elements; `Map.of()` also rejects null keys and values.

### Responsible use of AI-generated code
AI-generated code must be compiled, tested, reviewed for edge cases, and checked for readability and performance. Do not use code without understanding what it does.

## 2. Instructor demonstration — StreamDemo

The program filters marks of 50 or above, adds a PASS label, collects the result, and prints each item.

Source file: [code/StreamDemo.java](code/StreamDemo.java)

## 3. Student lab exercises — completed

1. Use `Predicate<Integer>` to test whether a mark is at least 75.
2. Use a stream to calculate the average of a list of marks.
3. Create a record named `Student` with `id`, `name`, and `mark` fields.

Completed solutions are available in [code/StudentLab.java](code/StudentLab.java).

## 4. Quick knowledge check — answers

**1. What makes an interface functional?**

A functional interface has exactly one abstract method. It can also contain default, static, and private methods.

**2. Differentiate intermediate and terminal stream operations.**

Intermediate operations such as `filter()` and `map()` are lazy and return another stream. Terminal operations such as `collect()`, `count()`, and `forEach()` trigger stream processing and produce a result or action.

**3. Why should a stream pipeline avoid modifying shared state?**

Changing shared state can cause side effects, race conditions, and unpredictable results, particularly when a parallel stream is used. Prefer operations that transform and return values.

**4. When is Optional useful?**

Use `Optional` when a method may not be able to return a value. It makes the possibility of absence clear and encourages callers to handle it explicitly.

## 5. How to compile and run

Open a terminal in the `Module 1` folder and run:

```bash
javac -d out code/StreamDemo.java code/StudentLab.java
java -cp out StreamDemo
java -cp out StudentLab
```

Requirements: JDK 21 or another compatible Java release.

## 6. Expected output

### StreamDemo
```text
PASS: 67
PASS: 81
PASS: 90
```

### StudentLab
```text
Is 82 a distinction mark (75 or above)? true
Average mark: 71.00
Student[id=101, name=Arun, mark=82]
Student[id=102, name=Meena, mark=68]
Student[id=103, name=Kavin, mark=63]
```

## 7. Verification checklist

- [ ] Compile both Java files.
- [ ] Run both programs.
- [ ] Check the Predicate result.
- [ ] Check the calculated average.
- [ ] Confirm the Student record stores all three fields.
- [ ] Review the code and understand each operation.
