import java.util.List;
import java.util.function.Predicate;

public class StudentLab {

    public record Student(int id, String name, int mark) {
    }

    public static void main(String[] args) {

        // Exercise 1: Check whether a mark is at least 75.
        Predicate<Integer> distinctionMark = mark -> mark >= 75;

        int markToCheck = 82;

        System.out.println(
                "Is " + markToCheck
                        + " a distinction mark (75 or above)? "
                        + distinctionMark.test(markToCheck)
        );

        // Exercise 2: Calculate the average mark using a stream.
        List<Integer> marks = List.of(82, 68, 63);

        double average = marks.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        System.out.printf("Average mark: %.2f%n", average);

        // Exercise 3: Create Student records with id, name, and mark.
        List<Student> students = List.of(
                new Student(101, "Arun", 82),
                new Student(102, "Meena", 68),
                new Student(103, "Kavin", 63)
        );

        students.forEach(System.out::println);
    }
}
