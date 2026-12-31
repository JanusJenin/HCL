# Module 7 — Backend Testing and Code Quality

## Learning Outcome
Test backend code automatically and improve code quality using testing and coverage tools.

## 1. Core Notes

- **JUnit 5** is used to write and run Java tests.
- Arrange, Act, Assert (AAA) means prepare data, run the method, and check the result.
- Assertions such as `assertEquals()`, `assertTrue()`, and `assertThrows()` check expected behavior.
- **Parameterized tests** run the same test with different input values.
- **Mockito** creates fake dependencies for testing. Stubbing gives a fake response; verification checks whether a method was called.
- **Unit testing** checks one small class or method separately.
- **Integration testing** checks whether multiple parts work together.
- `@SpringBootTest` loads the Spring application context. `MockMvc` tests HTTP controller behavior without starting a real server.
- **JaCoCo** measures code coverage. High coverage does not guarantee that the tests are correct.
- **SonarQube** helps find bugs, security issues, and code smells.
- Tests should include normal values, boundary values, invalid inputs, and failure cases.

## 2. JUnit 5 — Calculator Example

**Calculator.java**

```java
public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return a / b;
    }
}
```

**CalculatorTest.java**

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void addsTwoNumbers() {
        assertEquals(9, calculator.add(4, 5));
    }

    @Test
    void divisionByZeroThrowsException() {
        assertThrows(ArithmeticException.class,
                () -> calculator.divide(10, 0));
    }
}
```

## 3. Student Lab Exercises — Solutions

### Exercise 1: Write parameterized tests for a grade calculator

**GradeCalculator.java**

```java
public class GradeCalculator {
    public String getGrade(int mark) {
        if (mark < 0 || mark > 100) {
            throw new IllegalArgumentException("Invalid mark");
        }
        if (mark >= 75) return "A";
        if (mark >= 50) return "B";
        return "C";
    }
}
```

**GradeCalculatorTest.java**

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradeCalculatorTest {
    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
        "90, A",
        "75, A",
        "74, B",
        "50, B",
        "49, C",
        "0, C"
    })
    void checksGrade(int mark, String expected) {
        assertEquals(expected, calculator.getGrade(mark));
    }

    @ParameterizedTest
    @CsvSource({"-1", "101"})
    void rejectsInvalidMarks(int mark) {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.getGrade(mark));
    }
}
```

### Exercise 2: Mock a repository in a service test

**Student.java**

```java
public class Student {
    private final Long id;
    private final String name;

    public Student(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
```

**StudentRepository.java**

```java
import java.util.Optional;

public interface StudentRepository {
    Optional<Student> findById(Long id);
}
```

**StudentService.java**

```java
import java.util.Optional;

public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Optional<Student> findStudent(Long id) {
        return repository.findById(id);
    }
}
```

**StudentServiceTest.java**

```java
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StudentServiceTest {
    @Test
    void returnsStudentFromRepository() {
        StudentRepository repository = mock(StudentRepository.class);
        Student student = new Student(1L, "Asha");
        when(repository.findById(1L)).thenReturn(Optional.of(student));

        StudentService service = new StudentService(repository);
        Optional<Student> result = service.findStudent(1L);

        assertTrue(result.isPresent());
        assertEquals("Asha", result.get().getName());
        verify(repository).findById(1L);
    }
}
```

### Exercise 3: Add one MockMvc test for a REST endpoint

Example controller:

```java
@RestController
class HelloController {
    @GetMapping("/hello")
    String hello() {
        return "Hello Student";
    }
}
```

Example test in a Spring Boot project:

```java
@WebMvcTest(HelloController.class)
class HelloControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsHelloMessage() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Student"));
    }
}
```

Add the required static imports from `MockMvcRequestBuilders`, `MockMvcResultMatchers`, and JUnit.

### Exercise 4: Generate a JaCoCo coverage report

1. Add the JaCoCo Maven plugin to the project's `pom.xml`.
2. Run `mvn clean verify`.
3. Open `target/site/jacoco/index.html` in a browser.
4. Check the classes and lines that were not executed.
5. Add tests for missing conditions and failure cases.

**Example Maven plugin**

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>verify</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

**Explanation:** Uncovered lines are lines that the tests did not execute. They may include missing branches or error-handling paths. Coverage is useful, but it does not prove that the tests check the correct behavior.

## 4. Quick Knowledge Check — Answers

1. **What is the difference between unit and integration testing?**  
   Unit testing checks one small part separately. Integration testing checks whether multiple parts work correctly together.

2. **What does Mockito verify?**  
   Mockito verifies whether a method on a mock object was called, and can check how many times it was called.

3. **Does 100% line coverage guarantee defect-free software?**  
   No. It only means all lines were executed. Tests may still have incorrect or missing assertions.

4. **What is a code smell?**  
   A code smell is a sign that code may be difficult to understand, test, or maintain.

## 5. Run Tests

For a Maven project, run:

```bash
mvn clean test
```

For a JaCoCo report, run:

```bash
mvn clean verify
```

**Result:** Automated tests help find problems early and make backend applications more reliable.
